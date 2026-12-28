import React, { useState, useEffect, useRef, useMemo } from 'react';
import { BUSReportRecord, CodeUnit } from '../types';
import {
  BUS_MAJOR_COMPONENTS,
  BUS_PERIODICAL_SERVICE_CODES,
  BUS_FAILURE_CODES,
  BUS_DIAGNOSIS_CODES,
  BUS_REASON_CODES_BY_DIAGNOSIS,
  BUS_ALL_REASON_CODES,
  BUS_FINDING_CODES,
  BUS_AREA_CODES,
  BUS_ACTION_CODES,
  BUS_SPECIAL_INSTRUCTIONS,
  PERIODICAL_SERVICE_MAJOR_CODE,
  PERIODICAL_SERVICE_MAJOR_DESC,
  isPeriodicalServiceCode,
  formatBusCodePair,
} from '../constants/busCodes';
import { CodeUnitSelector } from './CodeUnitSelector';
import { PhotoUploader } from './PhotoUploader';
import { PhotoPreviewModal } from './PhotoPreviewModal';
import { WhatsAppGroupShareModal } from './WhatsAppGroupShareModal';
import { formatBusWhatsApp, getBusPhotos, shareToWhatsApp } from '../utils/whatsappFormatter';
import { formatDateForInput } from '../utils/dateUtils';
import { getVaultPhotos, readVaultPhotosAsync } from '../services/photoStorageService';
import {
  X,
  ClipboardCheck,
  Save,
  MessageSquare,
  CheckCircle,
  Users,
  Printer,
  Camera,
  Wrench,
  AlertTriangle,
  Search,
  Info,
} from 'lucide-react';

interface BusModalProps {
  isOpen: boolean;
  onClose: () => void;
  units: CodeUnit[];
  onSave: (item: BUSReportRecord) => Promise<void>;
  initialCodeUnit?: string;
  itemToEdit?: BUSReportRecord | null;
  defaultPicMekanik?: string;
  onPrintPreview?: (item: BUSReportRecord) => void;
}

export const BusModal: React.FC<BusModalProps> = ({
  isOpen,
  onClose,
  units,
  onSave,
  initialCodeUnit = '',
  itemToEdit = null,
  defaultPicMekanik = '',
  onPrintPreview,
}) => {
  const [codeUnit, setCodeUnit] = useState(initialCodeUnit);
  const [hm, setHm] = useState<string>('');
  const [tanggal, setTanggal] = useState<string>(new Date().toISOString().slice(0, 10));
  const [woMo, setWoMo] = useState('');
  const [picMekanik, setPicMekanik] = useState(defaultPicMekanik);

  // Hierarchy selection state
  const [majorGroupCode, setMajorGroupCode] = useState<string>('');
  const [periodicalCode, setPeriodicalCode] = useState<string>('');
  const [componentSectionCode, setComponentSectionCode] = useState<string>('');
  const [subCompCode, setSubCompCode] = useState<string>('');
  const [symptomCode, setSymptomCode] = useState<string>('');

  // Menu 1 Problem, Analysis & Action Repair fields
  const [receivedProblemDescription, setReceivedProblemDescription] = useState<string>('');
  const [actualProblemDescription, setActualProblemDescription] = useState<string>('');
  const [operatorNote, setOperatorNote] = useState<string>('');
  const [problemBerulang, setProblemBerulang] = useState<'YA' | 'TIDAK'>('TIDAK');
  const [why1, setWhy1] = useState<string>('');
  const [why2, setWhy2] = useState<string>('');
  const [why3, setWhy3] = useState<string>('');
  const [actionRepair, setActionRepair] = useState<string>('');
  const [partNumberCausingFailure, setPartNumberCausingFailure] = useState<string>('');

  // Problem & Action codes
  const [failureCode, setFailureCode] = useState<string>('');
  const [diagnosisCode, setDiagnosisCode] = useState<string>('');
  const [reasonCode, setReasonCode] = useState<string>('');
  const [showAllReasons, setShowAllReasons] = useState<boolean>(false);
  const [findingCode, setFindingCode] = useState<string>('');
  const [areaCode, setAreaCode] = useState<string>('');
  const [actionCode, setActionCode] = useState<string>('');
  const [specialInstructionCode, setSpecialInstructionCode] = useState<string>('');
  const [rfuDate, setRfuDate] = useState<string>('');
  const [rfuTime, setRfuTime] = useState<string>('');
  const [catatanTambahan, setCatatanTambahan] = useState<string>('');

  // Quick hierarchy filter
  const [hierarchyFilter, setHierarchyFilter] = useState<string>('');

  const [photoUrls, setPhotoUrls] = useState<string[]>([]);
  const [photoUrl, setPhotoUrl] = useState<string | undefined>(itemToEdit?.photoUrl);
  const [previewPhoto, setPreviewPhoto] = useState<{
    urls: string[];
    index: number;
    title: string;
    subtitle?: string;
  } | null>(null);

  const [isSubmitting, setIsSubmitting] = useState(false);
  const [savedItem, setSavedItem] = useState<BUSReportRecord | null>(null);
  const [waToast, setWaToast] = useState<string | null>(null);
  const [groupShareData, setGroupShareData] = useState<{
    title: string;
    message: string;
    photoUrls: string[];
  } | null>(null);
  const [formError, setFormError] = useState<string | null>(null);

  const initializedSessionKeyRef = useRef<string | null>(null);
  const hasUserEditedPhotosRef = useRef<boolean>(false);

  useEffect(() => {
    setFormError(null);
    setWaToast(null);
    if (!isOpen) {
      initializedSessionKeyRef.current = null;
      setSavedItem(null);
      return;
    }

    const sessionKey = itemToEdit ? `EDIT:${itemToEdit.id}` : `NEW:${initialCodeUnit || ''}`;
    if (initializedSessionKeyRef.current === sessionKey) {
      return;
    }
    initializedSessionKeyRef.current = sessionKey;
    hasUserEditedPhotosRef.current = false;

    if (itemToEdit) {
      setCodeUnit(itemToEdit.codeUnit || '');
      setHm(itemToEdit.hm ? String(itemToEdit.hm) : '');
      setTanggal(formatDateForInput(itemToEdit.tanggal) || new Date().toISOString().slice(0, 10));
      setWoMo(itemToEdit.woMo || '');
      setPicMekanik(itemToEdit.picMekanik || defaultPicMekanik || '');

      const isPer =
        isPeriodicalServiceCode(itemToEdit.majorComponentCode) ||
        isPeriodicalServiceCode(itemToEdit.componentSectionCode);
      if (isPer) {
        const pCode =
          BUS_PERIODICAL_SERVICE_CODES.find(
            p =>
              p.code === itemToEdit.componentSectionCode ||
              p.code === itemToEdit.majorComponentCode ||
              p.code === itemToEdit.symptomCode
          )?.code || '';
        setMajorGroupCode(PERIODICAL_SERVICE_MAJOR_CODE);
        setPeriodicalCode(pCode);
        setComponentSectionCode(pCode);
        setSubCompCode(pCode);
        setSymptomCode(pCode);
      } else {
        setMajorGroupCode(itemToEdit.majorComponentCode || '');
        setPeriodicalCode('');
        setComponentSectionCode(itemToEdit.componentSectionCode || '');
        setSubCompCode(itemToEdit.subCompCode || '');
        setSymptomCode(itemToEdit.symptomCode || '');
      }

      setReceivedProblemDescription(itemToEdit.receivedProblemDescription || '');
      setActualProblemDescription(itemToEdit.actualProblemDescription || '');
      setOperatorNote(itemToEdit.operatorNote || '');
      setProblemBerulang(itemToEdit.problemBerulang === 'YA' ? 'YA' : 'TIDAK');
      setWhy1(itemToEdit.why1 || '');
      setWhy2(itemToEdit.why2 || '');
      setWhy3(itemToEdit.why3 || '');
      setActionRepair(itemToEdit.actionRepair || '');
      setPartNumberCausingFailure(itemToEdit.partNumberCausingFailure || '');

      setFailureCode(itemToEdit.failureCode || '');
      setDiagnosisCode(itemToEdit.diagnosisCode || '');
      setReasonCode(itemToEdit.reasonCode || '');
      // Auto enable showAllReasons if existing reason does not match diagnosis prefix
      const matchesDiag =
        !itemToEdit.diagnosisCode ||
        !itemToEdit.reasonCode ||
        itemToEdit.reasonCode.startsWith(itemToEdit.diagnosisCode);
      setShowAllReasons(!matchesDiag);
      setFindingCode(itemToEdit.findingCode || '');
      setAreaCode(itemToEdit.areaCode || '');
      setActionCode(itemToEdit.actionCode || '');
      setSpecialInstructionCode(itemToEdit.specialInstructionCode || '');
      setRfuDate(itemToEdit.rfuDate ? formatDateForInput(itemToEdit.rfuDate) : '');
      setRfuTime(itemToEdit.rfuTime || '');
      setCatatanTambahan(itemToEdit.catatanTambahan || '');
      setHierarchyFilter('');

      const directPhotos = (
        itemToEdit.photoUrls && itemToEdit.photoUrls.length > 0
          ? itemToEdit.photoUrls
          : itemToEdit.photoUrl
          ? [itemToEdit.photoUrl]
          : []
      ).filter(Boolean);
      const vaultPhotos = getVaultPhotos('BUS', itemToEdit.id) || [];
      const existingPhotos = directPhotos.length > 0 ? [...directPhotos] : [...vaultPhotos];
      setPhotoUrls(existingPhotos);
      setPhotoUrl(existingPhotos[0] || undefined);

      if (existingPhotos.length === 0) {
        const targetId = itemToEdit.id;
        void readVaultPhotosAsync('BUS', targetId).then(dbPhotos => {
          if (
            dbPhotos &&
            dbPhotos.length > 0 &&
            !hasUserEditedPhotosRef.current &&
            initializedSessionKeyRef.current === `EDIT:${targetId}`
          ) {
            setPhotoUrls([...dbPhotos]);
            setPhotoUrl(dbPhotos[0]);
          }
        });
      }

      setSavedItem(null);
    } else {
      const matchedUnit = initialCodeUnit
        ? units.find(u => u.codeUnit.trim().toUpperCase() === initialCodeUnit.trim().toUpperCase())
        : undefined;
      setCodeUnit(initialCodeUnit || '');
      setHm(matchedUnit?.currentHm ? String(matchedUnit.currentHm) : '');
      setTanggal(new Date().toISOString().slice(0, 10));
      setWoMo('');
      setPicMekanik(defaultPicMekanik || '');
      setMajorGroupCode('');
      setPeriodicalCode('');
      setComponentSectionCode('');
      setSubCompCode('');
      setSymptomCode('');
      setReceivedProblemDescription('');
      setActualProblemDescription('');
      setOperatorNote('');
      setProblemBerulang('TIDAK');
      setWhy1('');
      setWhy2('');
      setWhy3('');
      setActionRepair('');
      setPartNumberCausingFailure('');
      setFailureCode('');
      setDiagnosisCode('');
      setReasonCode('');
      setShowAllReasons(false);
      setFindingCode('');
      setAreaCode('');
      setActionCode('');
      setSpecialInstructionCode('');
      setRfuDate('');
      setRfuTime('');
      setCatatanTambahan('');
      setHierarchyFilter('');
      setPhotoUrls([]);
      setPhotoUrl(undefined);
      setSavedItem(null);
    }
  }, [itemToEdit, initialCodeUnit, defaultPicMekanik, isOpen, units]);

  const isPeriodicalMode = majorGroupCode === PERIODICAL_SERVICE_MAJOR_CODE;

  const selectedMajorObj = useMemo(
    () => BUS_MAJOR_COMPONENTS.find(m => m.code === majorGroupCode) || null,
    [majorGroupCode]
  );

  const selectedSectionObj = useMemo(() => {
    if (!selectedMajorObj) return null;
    return selectedMajorObj.sections.find(s => s.code === componentSectionCode) || null;
  }, [selectedMajorObj, componentSectionCode]);

  const filteredSections = useMemo(() => {
    if (!selectedMajorObj) return [];
    const q = hierarchyFilter.trim().toLowerCase();
    if (!q) return selectedMajorObj.sections;
    return selectedMajorObj.sections.filter(
      s =>
        s.code.toLowerCase().includes(q) ||
        s.description.toLowerCase().includes(q) ||
        s.subComponents.some(
          sub => sub.code.toLowerCase().includes(q) || sub.description.toLowerCase().includes(q)
        )
    );
  }, [selectedMajorObj, hierarchyFilter]);

  const filteredSubComps = useMemo(() => {
    if (!selectedSectionObj) return [];
    const q = hierarchyFilter.trim().toLowerCase();
    if (!q) return selectedSectionObj.subComponents;
    const matches = selectedSectionObj.subComponents.filter(
      sub => sub.code.toLowerCase().includes(q) || sub.description.toLowerCase().includes(q)
    );
    return matches.length > 0 ? matches : selectedSectionObj.subComponents;
  }, [selectedSectionObj, hierarchyFilter]);

  const filteredSymptoms = useMemo(() => {
    if (!selectedMajorObj) return [];
    const q = hierarchyFilter.trim().toLowerCase();
    if (!q) return selectedMajorObj.symptoms;
    const matches = selectedMajorObj.symptoms.filter(
      sym => sym.code.toLowerCase().includes(q) || sym.description.toLowerCase().includes(q)
    );
    return matches.length > 0 ? matches : selectedMajorObj.symptoms;
  }, [selectedMajorObj, hierarchyFilter]);

  const availableReasonGroups = useMemo(() => {
    if (showAllReasons || !diagnosisCode) return BUS_REASON_CODES_BY_DIAGNOSIS;
    return BUS_REASON_CODES_BY_DIAGNOSIS.filter(g => g.diagnosisCode === diagnosisCode);
  }, [diagnosisCode, showAllReasons]);

  if (!isOpen) return null;

  const handleSelectMajorGroup = (nextCode: string) => {
    setMajorGroupCode(nextCode);
    setPeriodicalCode('');
    setComponentSectionCode('');
    setSubCompCode('');
    setSymptomCode('');
  };

  const handleSelectPeriodicalCode = (nextCode: string) => {
    setPeriodicalCode(nextCode);
    setComponentSectionCode(nextCode);
    setSubCompCode(nextCode);
    setSymptomCode(nextCode);
  };

  const handleSelectSection = (nextSectionCode: string) => {
    setComponentSectionCode(nextSectionCode);
    const sec = selectedMajorObj?.sections.find(s => s.code === nextSectionCode);
    if (sec && sec.subComponents.length === 1) {
      setSubCompCode(sec.subComponents[0].code);
    } else {
      setSubCompCode('');
    }
  };

  const handleSelectDiagnosis = (nextDiagCode: string) => {
    setDiagnosisCode(nextDiagCode);
    if (!showAllReasons && reasonCode && !reasonCode.startsWith(nextDiagCode)) {
      setReasonCode('');
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const cleanUnit = codeUnit.trim().toUpperCase();
    if (!cleanUnit) {
      setFormError('Pilih atau masukkan Code Unit terlebih dahulu.');
      return;
    }
    if (!picMekanik.trim()) {
      setFormError('Mohon isi nama PIC Mekanik.');
      return;
    }
    if (!majorGroupCode) {
      setFormError('Mohon pilih Major Component.');
      return;
    }

    let resolvedMajorCode = '';
    let resolvedMajorDesc = '';
    let resolvedSectionCode = '';
    let resolvedSectionDesc = '';
    let resolvedSubCode = '';
    let resolvedSubDesc = '';
    let resolvedSymptomCode = '';
    let resolvedSymptomDesc = '';

    if (isPeriodicalMode) {
      const pObj = BUS_PERIODICAL_SERVICE_CODES.find(p => p.code === periodicalCode);
      if (!pObj) {
        setFormError('Mohon pilih kode Periodical Service (9000–9290).');
        return;
      }
      // User rule: Major Component = Component Section = Sub Comp = Symptom Code
      resolvedMajorCode = pObj.code;
      resolvedMajorDesc = pObj.description;
      resolvedSectionCode = pObj.code;
      resolvedSectionDesc = pObj.description;
      resolvedSubCode = pObj.code;
      resolvedSubDesc = pObj.description;
      resolvedSymptomCode = pObj.code;
      resolvedSymptomDesc = pObj.description;
    } else {
      if (!selectedMajorObj) {
        setFormError('Major Component tidak valid.');
        return;
      }
      const secObj = selectedMajorObj.sections.find(s => s.code === componentSectionCode);
      if (!secObj) {
        setFormError('Mohon pilih Component Section.');
        return;
      }
      const subObj = secObj.subComponents.find(sub => sub.code === subCompCode);
      if (!subObj) {
        setFormError('Mohon pilih Sub Comp / Parts Group.');
        return;
      }
      const symObj = selectedMajorObj.symptoms.find(sym => sym.code === symptomCode);
      if (!symObj) {
        setFormError('Mohon pilih Symptom Code & Description.');
        return;
      }
      resolvedMajorCode = selectedMajorObj.code;
      resolvedMajorDesc = selectedMajorObj.description;
      resolvedSectionCode = secObj.code;
      resolvedSectionDesc = secObj.description;
      resolvedSubCode = subObj.code;
      resolvedSubDesc = subObj.description;
      resolvedSymptomCode = symObj.code;
      resolvedSymptomDesc = symObj.description;
    }

    const failObj = BUS_FAILURE_CODES.find(f => f.code === failureCode);
    if (!failObj) {
      setFormError('Mohon pilih Failure Code.');
      return;
    }
    const diagObj = BUS_DIAGNOSIS_CODES.find(d => d.code === diagnosisCode);
    if (!diagObj) {
      setFormError('Mohon pilih Diagnosis Code.');
      return;
    }
    const reasonObj = BUS_ALL_REASON_CODES.find(r => r.code === reasonCode);
    if (!reasonObj) {
      setFormError('Mohon pilih Reason Code.');
      return;
    }
    const findObj = BUS_FINDING_CODES.find(f => f.code === findingCode);
    if (!findObj) {
      setFormError('Mohon pilih Finding Code.');
      return;
    }
    const areaObj = BUS_AREA_CODES.find(a => a.code === areaCode);
    if (!areaObj) {
      setFormError('Mohon pilih Area Code.');
      return;
    }
    const actObj = BUS_ACTION_CODES.find(a => a.code === actionCode);
    if (!actObj) {
      setFormError('Mohon pilih Action Code.');
      return;
    }

    const specialObj = specialInstructionCode
      ? BUS_SPECIAL_INSTRUCTIONS.find(s => s.code === specialInstructionCode)
      : undefined;

    setFormError(null);

    try {
      setIsSubmitting(true);
      const generatedId = itemToEdit
        ? itemToEdit.id
        : `BUS-${cleanUnit}-${Date.now().toString().slice(-4)}`;
      const finalPhotos = photoUrls.filter(Boolean);

      const record: BUSReportRecord = {
        id: generatedId,
        codeUnit: cleanUnit,
        hm: Number(hm) || 0,
        tanggal: tanggal || new Date().toISOString().slice(0, 10),
        woMo: woMo.trim().toUpperCase(),
        picMekanik: picMekanik.trim(),
        majorComponentCode: resolvedMajorCode,
        majorComponentDesc: resolvedMajorDesc,
        componentSectionCode: resolvedSectionCode,
        componentSectionDesc: resolvedSectionDesc,
        subCompCode: resolvedSubCode,
        subCompDesc: resolvedSubDesc,
        symptomCode: resolvedSymptomCode,
        symptomDesc: resolvedSymptomDesc,
        receivedProblemDescription: receivedProblemDescription.trim(),
        actualProblemDescription: actualProblemDescription.trim(),
        operatorNote: operatorNote.trim(),
        problemBerulang,
        why1: why1.trim(),
        why2: why2.trim(),
        why3: why3.trim(),
        actionRepair: actionRepair.trim(),
        partNumberCausingFailure: partNumberCausingFailure.trim().toUpperCase(),
        failureCode: failObj.code,
        failureDesc: failObj.description,
        diagnosisCode: diagObj.code,
        diagnosisDesc: diagObj.description,
        reasonCode: reasonObj.code,
        reasonDesc: reasonObj.description,
        findingCode: findObj.code,
        findingDesc: findObj.description,
        areaCode: areaObj.code,
        areaDesc: areaObj.description,
        actionCode: actObj.code,
        actionDesc: actObj.description,
        specialInstructionCode: specialObj?.code,
        specialInstructionDesc: specialObj?.description,
        rfuDate: rfuDate || '',
        rfuTime: rfuTime || '',
        catatanTambahan: catatanTambahan.trim(),
        photoUrl: finalPhotos.length > 0 ? finalPhotos[0] : undefined,
        photoUrls: finalPhotos,
        syncedToSheets: true,
        createdAt: itemToEdit ? itemToEdit.createdAt : new Date().toISOString(),
      };

      await onSave(record);
      setSavedItem(record);
    } catch (err: any) {
      setFormError(err?.message || 'Gagal menyimpan BUS Report');
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleReset = () => {
    setSavedItem(null);
    onClose();
  };

  const selectedPeriodicalObj = isPeriodicalMode
    ? BUS_PERIODICAL_SERVICE_CODES.find(p => p.code === periodicalCode)
    : null;

  const buildLiveEditRecord = (): BUSReportRecord | null => {
    if (!itemToEdit) return null;
    const finalPhotos = photoUrls.filter(Boolean);
    const pObj = isPeriodicalMode
      ? BUS_PERIODICAL_SERVICE_CODES.find(p => p.code === periodicalCode)
      : undefined;
    const secObj = !isPeriodicalMode
      ? selectedMajorObj?.sections.find(s => s.code === componentSectionCode)
      : undefined;
    const subObj = !isPeriodicalMode
      ? secObj?.subComponents.find(sub => sub.code === subCompCode)
      : undefined;
    const symObj = !isPeriodicalMode
      ? selectedMajorObj?.symptoms.find(sym => sym.code === symptomCode)
      : undefined;
    const failObj = BUS_FAILURE_CODES.find(f => f.code === failureCode);
    const diagObj = BUS_DIAGNOSIS_CODES.find(d => d.code === diagnosisCode);
    const reasonObj = BUS_ALL_REASON_CODES.find(r => r.code === reasonCode);
    const findObj = BUS_FINDING_CODES.find(f => f.code === findingCode);
    const areaObj = BUS_AREA_CODES.find(a => a.code === areaCode);
    const actObj = BUS_ACTION_CODES.find(a => a.code === actionCode);
    const specialObj = specialInstructionCode
      ? BUS_SPECIAL_INSTRUCTIONS.find(s => s.code === specialInstructionCode)
      : undefined;

    return {
      ...itemToEdit,
      codeUnit: codeUnit.trim().toUpperCase() || itemToEdit.codeUnit,
      hm: hm !== '' ? Number(hm) || 0 : itemToEdit.hm,
      tanggal: tanggal || itemToEdit.tanggal,
      woMo: woMo.trim().toUpperCase(),
      picMekanik: picMekanik.trim() || itemToEdit.picMekanik,
      majorComponentCode: pObj?.code || selectedMajorObj?.code || itemToEdit.majorComponentCode,
      majorComponentDesc: pObj?.description || selectedMajorObj?.description || itemToEdit.majorComponentDesc,
      componentSectionCode: pObj?.code || secObj?.code || itemToEdit.componentSectionCode,
      componentSectionDesc: pObj?.description || secObj?.description || itemToEdit.componentSectionDesc,
      subCompCode: pObj?.code || subObj?.code || itemToEdit.subCompCode,
      subCompDesc: pObj?.description || subObj?.description || itemToEdit.subCompDesc,
      symptomCode: pObj?.code || symObj?.code || itemToEdit.symptomCode,
      symptomDesc: pObj?.description || symObj?.description || itemToEdit.symptomDesc,
      receivedProblemDescription: receivedProblemDescription.trim(),
      actualProblemDescription: actualProblemDescription.trim(),
      operatorNote: operatorNote.trim(),
      problemBerulang,
      why1: why1.trim(),
      why2: why2.trim(),
      why3: why3.trim(),
      actionRepair: actionRepair.trim(),
      partNumberCausingFailure: partNumberCausingFailure.trim().toUpperCase(),
      failureCode: failObj?.code || itemToEdit.failureCode,
      failureDesc: failObj?.description || itemToEdit.failureDesc,
      diagnosisCode: diagObj?.code || itemToEdit.diagnosisCode,
      diagnosisDesc: diagObj?.description || itemToEdit.diagnosisDesc,
      reasonCode: reasonObj?.code || itemToEdit.reasonCode,
      reasonDesc: reasonObj?.description || itemToEdit.reasonDesc,
      findingCode: findObj?.code || itemToEdit.findingCode,
      findingDesc: findObj?.description || itemToEdit.findingDesc,
      areaCode: areaObj?.code || itemToEdit.areaCode,
      areaDesc: areaObj?.description || itemToEdit.areaDesc,
      actionCode: actObj?.code || itemToEdit.actionCode,
      actionDesc: actObj?.description || itemToEdit.actionDesc,
      specialInstructionCode: specialObj?.code,
      specialInstructionDesc: specialObj?.description,
      rfuDate: rfuDate || '',
      rfuTime: rfuTime || '',
      catatanTambahan: catatanTambahan.trim(),
      photoUrl: finalPhotos[0],
      photoUrls: finalPhotos,
    };
  };

  return (
    <div className="fixed inset-0 z-[60] flex items-center justify-center p-3 sm:p-4 bg-slate-950/80 backdrop-blur-sm animate-fade-in">
      <div className="bg-slate-900 border border-slate-800 rounded-2xl w-full max-w-3xl overflow-hidden shadow-2xl flex flex-col max-h-[92vh]">
        {/* Header */}
        <div className="px-5 py-4 border-b border-slate-800 flex items-center justify-between bg-slate-900/60 shrink-0">
          <div className="flex items-center space-x-2.5">
            <div className="p-2 bg-amber-500/10 text-amber-400 rounded-lg border border-amber-500/20">
              <ClipboardCheck className="w-5 h-5" />
            </div>
            <div>
              <h2 className="text-base font-bold text-white uppercase">
                {itemToEdit ? 'Edit BUS Report' : 'Input BUS Report'}
              </h2>
              <p className="text-xs text-slate-400">
                {itemToEdit
                  ? `Mengubah BUS Report ${itemToEdit.id} (${itemToEdit.codeUnit})`
                  : 'Klasifikasi Component, Symptom, Failure, Diagnosis, Reason, Finding, Area & Action (Sync Sheet BUS)'}
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={handleReset}
            className="p-1 text-slate-400 hover:text-white rounded-lg hover:bg-slate-800 transition"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Body */}
        <div className="p-4 sm:p-5 overflow-y-auto space-y-4 flex-1 text-xs">
          {savedItem ? (
            <div className="p-4 sm:p-5 text-center space-y-4">
              <div className="w-14 h-14 bg-emerald-500/20 text-emerald-400 rounded-full flex items-center justify-center mx-auto border border-emerald-500/30">
                <CheckCircle className="w-8 h-8" />
              </div>
              <div>
                <h3 className="text-base font-bold text-white">
                  {itemToEdit ? 'BUS Report Berhasil Diperbarui!' : 'BUS Report Berhasil Disimpan!'}
                </h3>
                <p className="text-xs text-slate-300 mt-1">
                  Unit: <strong className="text-amber-400 font-mono">{savedItem.codeUnit}</strong> | Major:{' '}
                  <strong className="font-mono text-white">
                    {formatBusCodePair(savedItem.majorComponentCode, savedItem.majorComponentDesc)}
                  </strong>
                </p>
                <p className="text-[11px] text-slate-400 mt-0.5">
                  Tersimpan di perangkat &amp; otomatis disinkronkan ke Google Sheet tab BUS.
                </p>
              </div>

              {/* Preview */}
              <div className="text-left bg-slate-950 border border-slate-800 rounded-xl p-3.5 font-mono text-[11px] text-slate-200 whitespace-pre-wrap max-h-60 overflow-y-auto">
                {formatBusWhatsApp(savedItem)}
              </div>

              {/* Saved Photos */}
              {getBusPhotos(savedItem).length > 0 && (
                <div className="text-left bg-slate-950 border border-slate-800 rounded-xl p-3 space-y-2">
                  <div className="flex items-center space-x-1.5 text-[11px] font-semibold text-amber-400">
                    <Camera className="w-3.5 h-3.5" />
                    <span>Foto Terlampir ({getBusPhotos(savedItem).length} Foto)</span>
                  </div>
                  <div className="flex flex-wrap gap-2">
                    {getBusPhotos(savedItem).map((pUrl, idx) => (
                      <button
                        key={idx}
                        type="button"
                        onClick={() =>
                          setPreviewPhoto({
                            urls: getBusPhotos(savedItem),
                            index: idx,
                            title: `Foto BUS ${savedItem.codeUnit}`,
                            subtitle: formatBusCodePair(
                              savedItem.majorComponentCode,
                              savedItem.majorComponentDesc
                            ),
                          })
                        }
                        className="w-16 h-16 rounded-lg overflow-hidden border border-slate-700 hover:border-amber-400 transition"
                      >
                        <img src={pUrl} alt={`Foto BUS ${idx + 1}`} loading="lazy" decoding="async" className="w-full h-full object-cover" />
                      </button>
                    ))}
                  </div>
                </div>
              )}

              {waToast && (
                <div className="p-2.5 rounded-xl bg-emerald-500/15 border border-emerald-500/30 text-emerald-300 text-[11px] font-semibold">
                  {waToast}
                </div>
              )}

              <div className="pt-2 grid grid-cols-1 sm:grid-cols-3 gap-2.5 max-w-lg mx-auto">
                <button
                  type="button"
                  onClick={() =>
                    shareToWhatsApp(formatBusWhatsApp(savedItem), {
                      photoUrls: getBusPhotos(savedItem),
                      title: `BUS Report ${savedItem.codeUnit}`,
                      onToast: msg => setWaToast(msg),
                    })
                  }
                  className="w-full py-2.5 px-3 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl text-xs font-bold flex items-center justify-center space-x-2 shadow-lg shadow-emerald-600/20 active:scale-95 transition"
                >
                  <MessageSquare className="w-4 h-4" />
                  <span>
                    {getBusPhotos(savedItem).length > 0
                      ? `Share WA (+${getBusPhotos(savedItem).length} Foto)`
                      : 'Share WA'}
                  </span>
                </button>

                <button
                  type="button"
                  onClick={() =>
                    setGroupShareData({
                      title: `BUS Report ${savedItem.codeUnit}`,
                      message: formatBusWhatsApp(savedItem),
                      photoUrls: getBusPhotos(savedItem),
                    })
                  }
                  className="w-full py-2.5 px-3 bg-teal-600 hover:bg-teal-500 text-white rounded-xl text-xs font-bold flex items-center justify-center space-x-2 shadow-lg shadow-teal-600/20 active:scale-95 transition"
                >
                  <Users className="w-4 h-4" />
                  <span>Group WA</span>
                </button>

                {onPrintPreview && (
                  <button
                    type="button"
                    onClick={() => {
                      const target = savedItem;
                      handleReset();
                      onPrintPreview(target);
                    }}
                    className="w-full py-2.5 px-3 bg-amber-500 hover:bg-amber-400 text-slate-950 rounded-xl text-xs font-bold flex items-center justify-center space-x-2 shadow-lg shadow-amber-500/20 active:scale-95 transition"
                  >
                    <Printer className="w-4 h-4" />
                    <span>PDF &amp; Print</span>
                  </button>
                )}
              </div>

              <div className="pt-2 border-t border-slate-800">
                <button
                  type="button"
                  onClick={handleReset}
                  className="px-6 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-xl text-xs font-medium"
                >
                  Tutup
                </button>
              </div>
            </div>
          ) : (
            <form id="bus-form" onSubmit={handleSubmit} className="space-y-4">
              {formError && (
                <div className="p-3 bg-rose-500/15 border border-rose-500/30 rounded-xl text-rose-300 text-xs font-semibold flex items-center space-x-2">
                  <AlertTriangle className="w-4 h-4 shrink-0" />
                  <span>{formError}</span>
                </div>
              )}
              {waToast && (
                <div className="p-2.5 rounded-xl bg-emerald-500/15 border border-emerald-500/30 text-emerald-300 text-[11px] font-semibold">
                  {waToast}
                </div>
              )}

              {/* Unit & Context Header */}
              <CodeUnitSelector
                units={units}
                selectedCodeUnit={codeUnit}
                label="CODE UNIT *"
                onChange={u => {
                  const nextUnit = u ? u.codeUnit : '';
                  setCodeUnit(nextUnit);
                  if (u && u.currentHm > 0 && (!itemToEdit || !hm || hm === '0')) {
                    setHm(String(u.currentHm));
                  }
                }}
              />

              <div className="grid grid-cols-1 sm:grid-cols-4 gap-3">
                <div>
                  <label className="block text-slate-300 font-semibold mb-1">HM Unit *</label>
                  <input
                    type="number"
                    min="0"
                    step="any"
                    required
                    value={hm}
                    onChange={e => setHm(e.target.value)}
                    placeholder="cth: 14520"
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                  />
                </div>

                <div>
                  <label className="block text-slate-300 font-semibold mb-1">Tanggal *</label>
                  <input
                    type="date"
                    required
                    value={tanggal}
                    onChange={e => setTanggal(e.target.value)}
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                  />
                </div>

                <div>
                  <label className="block text-slate-300 font-semibold mb-1">WO / MO (Opsional)</label>
                  <input
                    type="text"
                    value={woMo}
                    onChange={e => setWoMo(e.target.value)}
                    placeholder="cth: 11892045"
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono uppercase focus:border-amber-400 outline-none"
                  />
                </div>

                <div>
                  <label className="block text-slate-300 font-semibold mb-1">PIC Mekanik *</label>
                  <input
                    type="text"
                    required
                    value={picMekanik}
                    onChange={e => setPicMekanik(e.target.value)}
                    placeholder="Nama PIC Mekanik"
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white focus:border-amber-400 outline-none"
                  />
                </div>
              </div>

              {/* Section 1: HIERARCHY COMPONENT & SYMPTOM OF PROBLEM */}
              <div className="bg-slate-850/70 border border-slate-750 rounded-xl p-3.5 space-y-3">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2 border-b border-slate-800 pb-2">
                  <div className="flex items-center space-x-2">
                    <Wrench className="w-4 h-4 text-amber-400" />
                    <span className="text-xs font-bold text-white uppercase tracking-wide">
                      1. Hierarchy Component &amp; Symptom of Problem
                    </span>
                  </div>
                  <div className="relative sm:w-64">
                    <Search className="w-3.5 h-3.5 text-slate-400 absolute left-2.5 top-2" />
                    <input
                      type="text"
                      value={hierarchyFilter}
                      onChange={e => setHierarchyFilter(e.target.value)}
                      placeholder="Filter section / sub comp / symptom..."
                      className="w-full bg-slate-900 border border-slate-700 rounded-lg pl-8 pr-2.5 py-1 text-[11px] text-white placeholder-slate-500 focus:border-amber-400 outline-none"
                    />
                  </div>
                </div>

                {/* Major Component */}
                <div>
                  <label className="block text-slate-300 font-semibold mb-1">
                    Major Component *
                  </label>
                  <select
                    required
                    value={majorGroupCode}
                    onChange={e => handleSelectMajorGroup(e.target.value)}
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                  >
                    <option value="">-- Pilih Major Component (1000 – 9000+) --</option>
                    {BUS_MAJOR_COMPONENTS.map(m => (
                      <option key={m.code} value={m.code}>
                        {m.code} : {m.description}
                      </option>
                    ))}
                  </select>
                </div>

                {isPeriodicalMode ? (
                  <div className="space-y-3 bg-sky-500/5 border border-sky-500/25 rounded-xl p-3">
                    <div className="flex items-start space-x-2 text-[11px] text-sky-300">
                      <Info className="w-4 h-4 shrink-0 mt-0.5 text-sky-400" />
                      <span>
                        <strong>Aturan Periodical Service (9000+):</strong> Major Component = Component Section = Sub Comp / Parts Group = Symptom Code &amp; Description otomatis disamakan dengan kode Periodical Service yang dipilih.
                      </span>
                    </div>
                    <div>
                      <label className="block text-slate-200 font-semibold mb-1">
                        Pilih Kode Periodical Service &amp; Inspection (9000–9290) *
                      </label>
                      <select
                        required
                        value={periodicalCode}
                        onChange={e => handleSelectPeriodicalCode(e.target.value)}
                        className="w-full bg-slate-800 border border-sky-500/40 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                      >
                        <option value="">-- Pilih Jenis Periodical Service --</option>
                        {BUS_PERIODICAL_SERVICE_CODES.map(p => (
                          <option key={p.code} value={p.code}>
                            {p.code} : {p.description}
                          </option>
                        ))}
                      </select>
                    </div>
                    {selectedPeriodicalObj && (
                      <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 text-[11px] font-mono bg-slate-900/80 p-2.5 rounded-lg border border-slate-800">
                        <div>
                          <span className="text-slate-400">Major Component:</span>{' '}
                          <span className="text-amber-300 font-bold">
                            {formatBusCodePair(selectedPeriodicalObj.code, selectedPeriodicalObj.description)}
                          </span>
                        </div>
                        <div>
                          <span className="text-slate-400">Component Section:</span>{' '}
                          <span className="text-amber-300 font-bold">
                            {formatBusCodePair(selectedPeriodicalObj.code, selectedPeriodicalObj.description)}
                          </span>
                        </div>
                        <div>
                          <span className="text-slate-400">Sub Comp / Parts Group:</span>{' '}
                          <span className="text-amber-300 font-bold">
                            {formatBusCodePair(selectedPeriodicalObj.code, selectedPeriodicalObj.description)}
                          </span>
                        </div>
                        <div>
                          <span className="text-slate-400">Symptom Code:</span>{' '}
                          <span className="text-amber-300 font-bold">
                            {formatBusCodePair(selectedPeriodicalObj.code, selectedPeriodicalObj.description)}
                          </span>
                        </div>
                      </div>
                    )}
                  </div>
                ) : (
                  <>
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                      {/* Component Section */}
                      <div>
                        <label className="block text-slate-300 font-semibold mb-1">
                          Component Section *
                        </label>
                        <select
                          required
                          disabled={!selectedMajorObj}
                          value={componentSectionCode}
                          onChange={e => handleSelectSection(e.target.value)}
                          className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none disabled:opacity-50"
                        >
                          <option value="">
                            {selectedMajorObj
                              ? `-- Pilih Component Section (${filteredSections.length}) --`
                              : '-- Pilih Major Component dahulu --'}
                          </option>
                          {filteredSections.map(s => (
                            <option key={s.code} value={s.code}>
                              {s.code} : {s.description}
                            </option>
                          ))}
                        </select>
                      </div>

                      {/* Sub Comp / Parts Group */}
                      <div>
                        <label className="block text-slate-300 font-semibold mb-1">
                          Sub Comp / Parts Group *
                        </label>
                        <select
                          required
                          disabled={!selectedSectionObj}
                          value={subCompCode}
                          onChange={e => setSubCompCode(e.target.value)}
                          className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none disabled:opacity-50"
                        >
                          <option value="">
                            {selectedSectionObj
                              ? `-- Pilih Sub Comp (${filteredSubComps.length}) --`
                              : '-- Pilih Component Section dahulu --'}
                          </option>
                          {filteredSubComps.map(sub => (
                            <option key={sub.code} value={sub.code}>
                              {sub.code} : {sub.description}
                            </option>
                          ))}
                        </select>
                      </div>
                    </div>

                    {/* Symptom Code & Description */}
                    <div>
                      <label className="block text-slate-300 font-semibold mb-1">
                        Symptom Code &amp; Description *
                      </label>
                      <select
                        required
                        disabled={!selectedMajorObj}
                        value={symptomCode}
                        onChange={e => setSymptomCode(e.target.value)}
                        className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none disabled:opacity-50"
                      >
                        <option value="">
                          {selectedMajorObj
                            ? `-- Pilih Symptom Code (${filteredSymptoms.length}) --`
                            : '-- Pilih Major Component dahulu --'}
                        </option>
                        {filteredSymptoms.map(sym => (
                          <option key={sym.code} value={sym.code}>
                            {sym.code} : {sym.description}
                          </option>
                        ))}
                      </select>
                    </div>
                  </>
                )}

                {/* Problem Descriptions, Operator Note, Problem Berulang, Analysis Why 1-3, Action Repair & Part Number Causing Failure */}
                <div className="pt-3 border-t border-slate-800 space-y-3">
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <div>
                      <label className="block text-slate-300 font-semibold mb-1">
                        Received Problem Description
                      </label>
                      <textarea
                        rows={2}
                        value={receivedProblemDescription}
                        onChange={e => setReceivedProblemDescription(e.target.value)}
                        placeholder="Deskripsi keluhan / problem awal yang diterima..."
                        className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white focus:border-amber-400 outline-none resize-none"
                      />
                    </div>
                    <div>
                      <label className="block text-slate-300 font-semibold mb-1">
                        Actual Problem Description
                      </label>
                      <textarea
                        rows={2}
                        value={actualProblemDescription}
                        onChange={e => setActualProblemDescription(e.target.value)}
                        placeholder="Deskripsi temuan problem aktual setelah pengecekan..."
                        className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white focus:border-amber-400 outline-none resize-none"
                      />
                    </div>
                  </div>

                  <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 items-start">
                    <div className="sm:col-span-2">
                      <label className="block text-slate-300 font-semibold mb-1">
                        Operator Note
                      </label>
                      <input
                        type="text"
                        value={operatorNote}
                        onChange={e => setOperatorNote(e.target.value)}
                        placeholder="Catatan dari operator unit..."
                        className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white focus:border-amber-400 outline-none"
                      />
                    </div>

                    <div>
                      <label className="block text-slate-300 font-semibold mb-1">
                        Problem Berulang
                      </label>
                      <div className="grid grid-cols-2 gap-2">
                        {(['YA', 'TIDAK'] as const).map(opt => {
                          const active = problemBerulang === opt;
                          return (
                            <button
                              key={opt}
                              type="button"
                              onClick={() => setProblemBerulang(opt)}
                              className={`py-2 rounded-xl font-mono font-bold text-xs border transition ${
                                active
                                  ? opt === 'YA'
                                    ? 'bg-rose-500/20 text-rose-300 border-rose-500'
                                    : 'bg-emerald-500/20 text-emerald-300 border-emerald-500'
                                  : 'bg-slate-800 text-slate-400 border-slate-700 hover:border-slate-500'
                              }`}
                            >
                              {opt === 'YA' ? 'Ya' : 'Tidak'}
                            </button>
                          );
                        })}
                      </div>
                    </div>
                  </div>

                  {/* Analysis (Why 1, Why 2, Why 3) */}
                  <div className="bg-slate-900/70 border border-slate-800 rounded-xl p-3 space-y-2.5">
                    <span className="block text-[11px] font-bold uppercase tracking-wider text-amber-400">
                      Analysis (Root Cause — Why 1, Why 2, Why 3)
                    </span>
                    <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
                      <div>
                        <label className="block text-[11px] text-slate-300 font-semibold mb-1">Why 1</label>
                        <input
                          type="text"
                          value={why1}
                          onChange={e => setWhy1(e.target.value)}
                          placeholder="Penyebab tingkat 1..."
                          className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white focus:border-amber-400 outline-none"
                        />
                      </div>
                      <div>
                        <label className="block text-[11px] text-slate-300 font-semibold mb-1">Why 2</label>
                        <input
                          type="text"
                          value={why2}
                          onChange={e => setWhy2(e.target.value)}
                          placeholder="Penyebab tingkat 2..."
                          className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white focus:border-amber-400 outline-none"
                        />
                      </div>
                      <div>
                        <label className="block text-[11px] text-slate-300 font-semibold mb-1">Why 3</label>
                        <input
                          type="text"
                          value={why3}
                          onChange={e => setWhy3(e.target.value)}
                          placeholder="Penyebab tingkat 3..."
                          className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white focus:border-amber-400 outline-none"
                        />
                      </div>
                    </div>
                  </div>

                  <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                    <div className="sm:col-span-2">
                      <label className="block text-slate-300 font-semibold mb-1">
                        Action Repair
                      </label>
                      <textarea
                        rows={2}
                        value={actionRepair}
                        onChange={e => setActionRepair(e.target.value)}
                        placeholder="Detail tindakan perbaikan (repair) yang dilakukan..."
                        className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white focus:border-amber-400 outline-none resize-none"
                      />
                    </div>
                    <div>
                      <label className="block text-slate-300 font-semibold mb-1">
                        Part Number Causing Failure
                      </label>
                      <input
                        type="text"
                        value={partNumberCausingFailure}
                        onChange={e => setPartNumberCausingFailure(e.target.value)}
                        placeholder="cth: 600-319-3610"
                        className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono uppercase focus:border-amber-400 outline-none"
                      />
                    </div>
                  </div>
                </div>
              </div>

              {/* Section 2: FAILURE, DIAGNOSIS, REASON, FINDING, AREA, ACTION, SPECIAL INSTRUCTION */}
              <div className="bg-slate-850/70 border border-slate-750 rounded-xl p-3.5 space-y-3">
                <div className="border-b border-slate-800 pb-2">
                  <span className="text-xs font-bold text-white uppercase tracking-wide">
                    2. Failure, Diagnosis, Reason, Finding, Area &amp; Action Codes
                  </span>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                  {/* Failure Code */}
                  <div>
                    <label className="block text-slate-300 font-semibold mb-1">
                      Failure Code *
                    </label>
                    <select
                      required
                      value={failureCode}
                      onChange={e => setFailureCode(e.target.value)}
                      className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                    >
                      <option value="">-- Pilih Failure Code (1–29) --</option>
                      {BUS_FAILURE_CODES.map(f => (
                        <option key={f.code} value={f.code}>
                          {f.code} : {f.description}
                        </option>
                      ))}
                    </select>
                  </div>

                  {/* Diagnosis Code */}
                  <div>
                    <label className="block text-slate-300 font-semibold mb-1">
                      Diagnosis Code *
                    </label>
                    <select
                      required
                      value={diagnosisCode}
                      onChange={e => handleSelectDiagnosis(e.target.value)}
                      className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                    >
                      <option value="">-- Pilih Diagnosis Code (1–6) --</option>
                      {BUS_DIAGNOSIS_CODES.map(d => (
                        <option key={d.code} value={d.code}>
                          {d.code} : {d.description}
                        </option>
                      ))}
                    </select>
                  </div>
                </div>

                {/* Reason Code */}
                <div>
                  <div className="flex items-center justify-between mb-1">
                    <label className="block text-slate-300 font-semibold">
                      Reason Code *
                    </label>
                    <label className="flex items-center space-x-1.5 text-[11px] text-slate-400 cursor-pointer select-none">
                      <input
                        type="checkbox"
                        checked={showAllReasons}
                        onChange={e => setShowAllReasons(e.target.checked)}
                        className="rounded border-slate-600 bg-slate-800 text-amber-400 focus:ring-0"
                      />
                      <span>Tampilkan semua Reason Code (1A–6F)</span>
                    </label>
                  </div>
                  <select
                    required
                    value={reasonCode}
                    onChange={e => setReasonCode(e.target.value)}
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                  >
                    <option value="">
                      {diagnosisCode && !showAllReasons
                        ? `-- Pilih Reason untuk Diagnosis ${diagnosisCode} --`
                        : '-- Pilih Reason Code --'}
                    </option>
                    {availableReasonGroups.map(group => (
                      <optgroup key={group.diagnosisCode} label={group.diagnosisLabel}>
                        {group.reasons.map(r => (
                          <option key={r.code} value={r.code}>
                            {r.code} : {r.description}
                          </option>
                        ))}
                      </optgroup>
                    ))}
                  </select>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                  {/* Finding Code */}
                  <div>
                    <label className="block text-slate-300 font-semibold mb-1">
                      Finding Code *
                    </label>
                    <select
                      required
                      value={findingCode}
                      onChange={e => setFindingCode(e.target.value)}
                      className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                    >
                      <option value="">-- Pilih Finding (1–19) --</option>
                      {BUS_FINDING_CODES.map(f => (
                        <option key={f.code} value={f.code}>
                          {f.code} : {f.description}
                        </option>
                      ))}
                    </select>
                  </div>

                  {/* Area Code */}
                  <div>
                    <label className="block text-slate-300 font-semibold mb-1">
                      Area Code *
                    </label>
                    <select
                      required
                      value={areaCode}
                      onChange={e => setAreaCode(e.target.value)}
                      className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                    >
                      <option value="">-- Pilih Area Code --</option>
                      {BUS_AREA_CODES.map(a => (
                        <option key={a.code} value={a.code}>
                          {a.code} : {a.description}
                        </option>
                      ))}
                    </select>
                  </div>

                  {/* Action Code */}
                  <div>
                    <label className="block text-slate-300 font-semibold mb-1">
                      Action Code *
                    </label>
                    <select
                      required
                      value={actionCode}
                      onChange={e => setActionCode(e.target.value)}
                      className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                    >
                      <option value="">-- Pilih Action (1–25) --</option>
                      {BUS_ACTION_CODES.map(a => (
                        <option key={a.code} value={a.code}>
                          {a.code} : {a.description}
                        </option>
                      ))}
                    </select>
                  </div>
                </div>

                {/* Special Instruction (Optional) */}
                <div>
                  <label className="block text-slate-300 font-semibold mb-1">
                    Special Instruction <span className="text-slate-400 font-normal">(Opsional — jika relevan)</span>
                  </label>
                  <select
                    value={specialInstructionCode}
                    onChange={e => setSpecialInstructionCode(e.target.value)}
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                  >
                    <option value="">— Tidak Ada / Tidak Relevan —</option>
                    {BUS_SPECIAL_INSTRUCTIONS.map(s => (
                      <option key={s.code} value={s.code}>
                        {s.code} : {s.description}
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              {/* Section 3: RFU Date, RFU Time & Foto Problem */}
              <div className="bg-slate-850/70 border border-slate-750 rounded-xl p-3.5 space-y-3">
                <div className="border-b border-slate-800 pb-2">
                  <span className="text-xs font-bold text-white uppercase tracking-wide">
                    3. Ready For Use (RFU) &amp; Foto Problem
                  </span>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                  <div>
                    <label className="block text-slate-300 font-semibold mb-1">RFU Date</label>
                    <input
                      type="date"
                      value={rfuDate}
                      onChange={e => setRfuDate(e.target.value)}
                      className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                    />
                  </div>
                  <div>
                    <label className="block text-slate-300 font-semibold mb-1">RFU Time</label>
                    <input
                      type="time"
                      value={rfuTime}
                      onChange={e => setRfuTime(e.target.value)}
                      className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none"
                    />
                  </div>
                </div>

                <PhotoUploader
                  photoUrl={photoUrl}
                  photoUrls={photoUrls}
                  onChangePhotos={next => {
                    hasUserEditedPhotosRef.current = true;
                    setPhotoUrls(next);
                  }}
                  onChange={nextSingle => {
                    hasUserEditedPhotosRef.current = true;
                    setPhotoUrl(nextSingle);
                  }}
                  label="Foto Problem (Opsional)"
                  description="Unggah foto problem / temuan komponen untuk lampiran Share WA, PDF & Print"
                  onPreviewFullscreen={(url, idx, all) =>
                    setPreviewPhoto({
                      urls: all || [url],
                      index: idx || 0,
                      title: `Foto Problem: ${codeUnit || 'Unit'}`,
                      subtitle: woMo ? `WO/MO: ${woMo}` : 'BUS Report',
                    })
                  }
                />
              </div>

              {/* Catatan Tambahan */}
              <div>
                <label className="block text-slate-300 font-semibold mb-1">
                  Catatan Tambahan <span className="text-slate-400 font-normal">(Opsional)</span>
                </label>
                <textarea
                  rows={2}
                  value={catatanTambahan}
                  onChange={e => setCatatanTambahan(e.target.value)}
                  placeholder="Keterangan detail kronologi atau catatan mekanik di lapangan..."
                  className="w-full bg-slate-800 border border-slate-700 rounded-xl p-3 text-white focus:border-amber-400 outline-none resize-none"
                />
              </div>
            </form>
          )}
        </div>

        {/* Footer */}
        {!savedItem && (
          <div className="px-4 sm:px-5 py-3.5 border-t border-slate-800 bg-slate-900/80 flex flex-wrap items-center justify-between gap-2 shrink-0">
            <div className="flex items-center space-x-2">
              <button
                type="button"
                onClick={handleReset}
                className="px-3 py-2 text-xs text-slate-400 hover:text-white"
              >
                Batal
              </button>
              {itemToEdit && (
                <>
                  <button
                    type="button"
                    onClick={() => {
                      const target = buildLiveEditRecord() || itemToEdit;
                      shareToWhatsApp(formatBusWhatsApp(target), {
                        photoUrls: getBusPhotos(target),
                        title: `BUS Report ${target.codeUnit}`,
                        onToast: msg => setWaToast(msg),
                      });
                    }}
                    className="px-3 py-2 bg-emerald-600/20 hover:bg-emerald-600/35 text-emerald-300 border border-emerald-500/35 rounded-xl text-xs font-bold flex items-center space-x-1.5 transition"
                    title="Share data ini via WhatsApp"
                  >
                    <MessageSquare className="w-3.5 h-3.5" />
                    <span>Share WA</span>
                  </button>
                  {onPrintPreview && (
                    <button
                      type="button"
                      onClick={() => {
                        const target = buildLiveEditRecord() || itemToEdit;
                        handleReset();
                        onPrintPreview(target);
                      }}
                      className="px-3 py-2 bg-slate-800 hover:bg-slate-700 text-amber-300 border border-slate-700 rounded-xl text-xs font-bold flex items-center space-x-1.5 transition"
                      title="Export PDF / Print"
                    >
                      <Printer className="w-3.5 h-3.5" />
                      <span>PDF / Print</span>
                    </button>
                  )}
                </>
              )}
            </div>
            <button
              type="submit"
              form="bus-form"
              disabled={isSubmitting}
              className="py-2.5 px-5 bg-amber-500 hover:bg-amber-400 active:scale-95 text-slate-950 font-bold rounded-xl text-xs flex items-center space-x-2 transition shadow-lg shadow-amber-500/20 disabled:opacity-50"
            >
              <Save className="w-4 h-4" />
              <span>
                {isSubmitting
                  ? 'Menyimpan...'
                  : itemToEdit
                  ? 'Simpan Perubahan & Sync Sheet BUS'
                  : 'Simpan BUS Report & Sync Sheet BUS'}
              </span>
            </button>
          </div>
        )}
      </div>

      {previewPhoto && (
        <PhotoPreviewModal
          isOpen={true}
          onClose={() => setPreviewPhoto(null)}
          photoUrls={previewPhoto.urls}
          initialIndex={previewPhoto.index}
          title={previewPhoto.title}
          subtitle={previewPhoto.subtitle}
        />
      )}

      <WhatsAppGroupShareModal
        isOpen={!!groupShareData}
        onClose={() => setGroupShareData(null)}
        title={groupShareData?.title || ''}
        messageText={groupShareData?.message || ''}
        photoUrls={groupShareData?.photoUrls || []}
      />
    </div>
  );
};
