import React, { useState, useMemo } from 'react';
import { BUSReportRecord, CodeUnit } from '../types';
import { formatBusCodePair } from '../constants/busCodes';
import {
  ClipboardCheck,
  Plus,
  Search,
  MessageSquare,
  Printer,
  Calendar,
  Edit3,
  Trash2,
  Eye,
  Users,
  Gauge,
  Wrench,
  X,
  Camera,
} from 'lucide-react';
import { WhatsAppGroupShareModal } from '../components/WhatsAppGroupShareModal';
import { PhotoPreviewModal } from '../components/PhotoPreviewModal';
import { formatBusWhatsApp, getBusPhotos, shareToWhatsApp } from '../utils/whatsappFormatter';
import { formatDateForInput } from '../utils/dateUtils';

interface BusViewProps {
  busList: BUSReportRecord[];
  units?: CodeUnit[];
  onOpenCreate: () => void;
  onEditItem: (item: BUSReportRecord) => void;
  onDeleteItem: (item: BUSReportRecord) => void;
  onPrintPreview: (item: BUSReportRecord) => void;
  onViewItem?: (item: BUSReportRecord) => void;
  canCreate?: boolean;
  canEdit?: boolean;
  canDelete?: boolean;
  canExport?: boolean;
}

export const BusView: React.FC<BusViewProps> = ({
  busList,
  onOpenCreate,
  onEditItem,
  onDeleteItem,
  onPrintPreview,
  onViewItem,
  canCreate = true,
  canEdit = true,
  canDelete = true,
  canExport = true,
}) => {
  const [searchTerm, setSearchTerm] = useState('');
  const [filterUnit, setFilterUnit] = useState<string>('ALL');
  const [filterMajor, setFilterMajor] = useState<string>('ALL');
  const [filterDate, setFilterDate] = useState<string>('');
  const [groupShareData, setGroupShareData] = useState<{
    title: string;
    message: string;
    photoUrls: string[];
  } | null>(null);
  const [previewPhoto, setPreviewPhoto] = useState<{
    urls: string[];
    index: number;
    title: string;
  } | null>(null);

  const availableUnits = useMemo(
    () => Array.from(new Set(busList.map(b => b.codeUnit).filter(Boolean))),
    [busList]
  );

  const availableMajors = useMemo(() => {
    const map = new Map<string, string>();
    busList.forEach(b => {
      if (b.majorComponentCode) {
        map.set(
          b.majorComponentCode,
          formatBusCodePair(b.majorComponentCode, b.majorComponentDesc)
        );
      }
    });
    return Array.from(map.entries());
  }, [busList]);

  const filtered = busList.filter(item => {
    const q = searchTerm.trim().toLowerCase();
    const matchesSearch =
      !q ||
      item.codeUnit.toLowerCase().includes(q) ||
      (item.woMo || '').toLowerCase().includes(q) ||
      item.picMekanik.toLowerCase().includes(q) ||
      item.majorComponentCode.toLowerCase().includes(q) ||
      item.majorComponentDesc.toLowerCase().includes(q) ||
      item.componentSectionCode.toLowerCase().includes(q) ||
      item.componentSectionDesc.toLowerCase().includes(q) ||
      item.subCompCode.toLowerCase().includes(q) ||
      item.subCompDesc.toLowerCase().includes(q) ||
      item.symptomCode.toLowerCase().includes(q) ||
      item.symptomDesc.toLowerCase().includes(q) ||
      item.failureDesc.toLowerCase().includes(q) ||
      item.diagnosisDesc.toLowerCase().includes(q) ||
      item.reasonDesc.toLowerCase().includes(q) ||
      item.findingDesc.toLowerCase().includes(q) ||
      item.actionDesc.toLowerCase().includes(q) ||
      (item.specialInstructionDesc || '').toLowerCase().includes(q) ||
      (item.receivedProblemDescription || '').toLowerCase().includes(q) ||
      (item.actualProblemDescription || '').toLowerCase().includes(q) ||
      (item.operatorNote || '').toLowerCase().includes(q) ||
      (item.why1 || '').toLowerCase().includes(q) ||
      (item.why2 || '').toLowerCase().includes(q) ||
      (item.why3 || '').toLowerCase().includes(q) ||
      (item.actionRepair || '').toLowerCase().includes(q) ||
      (item.partNumberCausingFailure || '').toLowerCase().includes(q) ||
      (item.rfuDate || '').toLowerCase().includes(q) ||
      (item.catatanTambahan || '').toLowerCase().includes(q);

    const matchesUnit = filterUnit === 'ALL' || item.codeUnit === filterUnit;
    const matchesMajor = filterMajor === 'ALL' || item.majorComponentCode === filterMajor;
    const itemIsoDate = formatDateForInput(item.tanggal);
    const matchesDate = !filterDate || itemIsoDate === filterDate || item.tanggal === filterDate;
    return matchesSearch && matchesUnit && matchesMajor && matchesDate;
  });

  return (
    <div className="space-y-4 pb-20">
      {/* Toolbar */}
      <div className="bg-[#18181b] p-4 rounded border border-[rgba(242,239,235,0.1)] flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <span className="font-mono text-[10px] text-[rgba(242,239,235,0.5)] uppercase tracking-wider">
            Category:
          </span>
          <span className="font-syne font-extrabold text-base sm:text-lg text-[#f2efeb] tracking-tight ml-2 uppercase">
            BUS REPORT — COMPONENT FAILURE &amp; ACTION ANALYSIS
          </span>
          <p className="text-xs text-[rgba(242,239,235,0.5)] font-mono mt-0.5">
            Pelaporan kode komponen, symptom, failure, diagnosis, reason, finding, area &amp; action terintegrasi Google Sheet tab BUS
          </p>
        </div>

        {canCreate && (
          <button
            onClick={onOpenCreate}
            className="bg-[#facc15] hover:bg-[#fde047] text-[#111113] border-none px-4 py-2.5 rounded font-mono font-black text-xs uppercase tracking-wider flex items-center justify-center space-x-2 transition active:scale-95 shadow-md shadow-[#facc15]/20 shrink-0"
          >
            <Plus className="w-4 h-4" />
            <span>+ Tambah BUS Report</span>
          </button>
        )}
      </div>

      {/* Filter & Search Bar */}
      <div className="space-y-2.5">
        <div className="flex flex-col sm:flex-row gap-2.5">
          <div className="relative flex-1">
            <Search className="w-4 h-4 text-[rgba(242,239,235,0.4)] absolute left-3 top-2.5" />
            <input
              type="text"
              value={searchTerm}
              onChange={e => setSearchTerm(e.target.value)}
              placeholder="CARI BUS REPORT: Code Unit, WO/MO, Major Component, Symptom, Failure, Diagnosis, Action, PIC..."
              className="w-full bg-[#18181b] border border-[rgba(242,239,235,0.15)] hover:border-[rgba(242,239,235,0.25)] rounded pl-9 pr-3 py-2 text-xs font-mono text-[#f2efeb] placeholder-[rgba(242,239,235,0.4)] focus:border-[#facc15] outline-none transition"
            />
          </div>

          <div className="flex items-center space-x-1.5 shrink-0">
            <div className="relative flex items-center">
              <Calendar className="w-3.5 h-3.5 text-[rgba(242,239,235,0.45)] absolute left-2.5 pointer-events-none" />
              <input
                type="date"
                value={filterDate}
                onChange={e => setFilterDate(e.target.value)}
                className="bg-[#18181b] border border-[rgba(242,239,235,0.15)] rounded pl-8 pr-2.5 py-2 text-xs font-mono text-[#f2efeb] focus:border-[#facc15] outline-none"
                title="Filter berdasarkan tanggal BUS Report"
              />
            </div>
            {filterDate && (
              <button
                type="button"
                onClick={() => setFilterDate('')}
                className="p-2 rounded bg-[#18181b] border border-[rgba(242,239,235,0.15)] text-[rgba(242,239,235,0.6)] hover:text-[#f2efeb]"
                title="Reset filter tanggal"
              >
                <X className="w-3.5 h-3.5" />
              </button>
            )}
          </div>
        </div>

        {/* Unit & Major filters */}
        {(availableUnits.length > 0 || availableMajors.length > 0) && (
          <div className="flex flex-wrap items-center gap-2 text-xs">
            {availableUnits.length > 0 && (
              <div className="flex items-center space-x-1.5 overflow-x-auto pb-1">
                <span className="text-[11px] text-[rgba(242,239,235,0.5)] font-mono uppercase shrink-0">Unit:</span>
                <button
                  onClick={() => setFilterUnit('ALL')}
                  className={`px-2.5 py-1 rounded text-[11px] font-mono font-bold whitespace-nowrap transition border ${
                    filterUnit === 'ALL'
                      ? 'bg-[rgba(250,204,21,0.1)] text-[#facc15] border-[#facc15]'
                      : 'bg-[#18181b] text-[rgba(242,239,235,0.6)] border-[rgba(242,239,235,0.1)] hover:border-[rgba(242,239,235,0.25)]'
                  }`}
                >
                  Semua ({busList.length})
                </button>
                {availableUnits.map(u => {
                  const uCount = busList.filter(b => b.codeUnit === u).length;
                  return (
                    <button
                      key={`bus-unit-${u}`}
                      onClick={() => setFilterUnit(u)}
                      className={`px-2.5 py-1 rounded text-[11px] font-mono font-bold whitespace-nowrap transition border ${
                        filterUnit === u
                          ? 'bg-[rgba(250,204,21,0.1)] text-[#facc15] border-[#facc15]'
                          : 'bg-[#18181b] text-[rgba(242,239,235,0.6)] border-[rgba(242,239,235,0.1)] hover:border-[rgba(242,239,235,0.25)]'
                      }`}
                    >
                      {u} ({uCount})
                    </button>
                  );
                })}
              </div>
            )}

            {availableMajors.length > 1 && (
              <select
                value={filterMajor}
                onChange={e => setFilterMajor(e.target.value)}
                className="bg-[#18181b] border border-[rgba(242,239,235,0.15)] rounded px-2.5 py-1 text-[11px] font-mono text-[#f2efeb] focus:border-[#facc15] outline-none"
              >
                <option value="ALL">Semua Major Component</option>
                {availableMajors.map(([code, label]) => (
                  <option key={code} value={code}>
                    {label}
                  </option>
                ))}
              </select>
            )}
          </div>
        )}
      </div>

      {/* BUS Cards List */}
      <div className="space-y-3.5">
        {filtered.map((item, index) => {
          const photos = getBusPhotos(item);
          return (
            <div
              key={`${item.id}-${index}`}
              className="bg-[#18181b] border border-[rgba(242,239,235,0.1)] hover:border-[rgba(242,239,235,0.25)] rounded p-4 sm:p-5 space-y-3.5 transition shadow-sm"
            >
              {/* Top Header */}
              <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-3 border-b border-[rgba(242,239,235,0.08)] pb-3">
                <div>
                  <div className="flex flex-wrap items-center gap-2">
                    <h2 className="font-syne font-extrabold text-2xl tracking-tight text-[#f2efeb]">
                      {item.codeUnit}
                    </h2>
                    <span className="font-mono text-xs text-[#facc15] bg-[#facc15]/10 px-2 py-0.5 rounded border border-[#facc15]/30 font-bold">
                      {formatBusCodePair(item.majorComponentCode, item.majorComponentDesc)}
                    </span>
                    <span className="font-mono text-xs text-sky-400 bg-sky-500/10 px-2 py-0.5 rounded border border-sky-500/30 flex items-center space-x-1 tabular-nums">
                      <Gauge className="w-3 h-3" />
                      <span>HM: {item.hm ? item.hm.toLocaleString() : '-'}</span>
                    </span>
                    {item.woMo && (
                      <span className="font-mono text-[11px] text-emerald-300 bg-emerald-500/10 px-2 py-0.5 rounded border border-emerald-500/25">
                        WO/MO: {item.woMo}
                      </span>
                    )}
                    {item.problemBerulang && (
                      <span
                        className={`font-mono text-[11px] px-2 py-0.5 rounded border font-bold ${
                          item.problemBerulang === 'YA'
                            ? 'text-rose-300 bg-rose-500/15 border-rose-500/35'
                            : 'text-emerald-300 bg-emerald-500/10 border-emerald-500/25'
                        }`}
                      >
                        Berulang: {item.problemBerulang === 'YA' ? 'Ya' : 'Tidak'}
                      </span>
                    )}
                    {(item.rfuDate || item.rfuTime) && (
                      <span className="font-mono text-[11px] text-sky-300 bg-sky-500/10 px-2 py-0.5 rounded border border-sky-500/25">
                        RFU: {item.rfuDate || '-'} {item.rfuTime || ''}
                      </span>
                    )}
                  </div>
                  <div className="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-[rgba(242,239,235,0.55)] mt-1 font-mono">
                    <span className="flex items-center space-x-1">
                      <Calendar className="w-3.5 h-3.5 text-[rgba(242,239,235,0.4)]" />
                      <span>{item.tanggal}</span>
                    </span>
                    <span>•</span>
                    <span className="flex items-center space-x-1">
                      <Wrench className="w-3.5 h-3.5 text-[rgba(242,239,235,0.4)]" />
                      <span>PIC: {item.picMekanik || '-'}</span>
                    </span>
                    <span>•</span>
                    <span>{item.id}</span>
                  </div>
                </div>

                {/* Actions */}
                <div className="flex flex-wrap items-center gap-1.5 shrink-0">
                  {onViewItem && (
                    <button
                      onClick={() => onViewItem(item)}
                      title="Lihat Detail BUS Report"
                      className="w-8 h-8 rounded flex items-center justify-center bg-[rgba(242,239,235,0.06)] hover:bg-sky-500/20 border border-[rgba(242,239,235,0.1)] hover:border-sky-500/40 text-sky-400 transition"
                    >
                      <Eye className="w-4 h-4" />
                    </button>
                  )}
                  {canExport && (
                    <>
                      <button
                        onClick={() =>
                          shareToWhatsApp(formatBusWhatsApp(item), {
                            photoUrls: photos,
                            title: `BUS Report ${item.codeUnit}`,
                          })
                        }
                        title="Share Data via WhatsApp"
                        className="h-8 px-2.5 rounded flex items-center justify-center space-x-1 bg-[rgba(242,239,235,0.06)] hover:bg-emerald-500/20 border border-[rgba(242,239,235,0.1)] hover:border-emerald-500/40 text-emerald-400 text-[11px] font-mono font-bold transition"
                      >
                        <MessageSquare className="w-3.5 h-3.5" />
                        <span>WA</span>
                      </button>
                      <button
                        onClick={() =>
                          setGroupShareData({
                            title: `BUS Report ${item.codeUnit}`,
                            message: formatBusWhatsApp(item),
                            photoUrls: photos,
                          })
                        }
                        title="Share ke Group WhatsApp"
                        className="h-8 px-2.5 rounded flex items-center justify-center space-x-1 bg-emerald-600/20 hover:bg-emerald-600/35 border border-emerald-500/35 text-emerald-300 text-[11px] font-mono font-bold transition"
                      >
                        <Users className="w-3.5 h-3.5" />
                        <span className="hidden sm:inline">Group WA</span>
                      </button>
                      <button
                        onClick={() => onPrintPreview(item)}
                        title="Export PDF & Print BUS Report"
                        className="h-8 px-2.5 rounded flex items-center justify-center space-x-1 bg-[rgba(242,239,235,0.06)] hover:bg-[#facc15]/20 border border-[rgba(242,239,235,0.1)] hover:border-[#facc15]/40 text-[#facc15] text-[11px] font-mono font-bold transition"
                      >
                        <Printer className="w-3.5 h-3.5" />
                        <span>PDF / Print</span>
                      </button>
                    </>
                  )}
                  {canEdit && (
                    <button
                      onClick={() => onEditItem(item)}
                      title="Edit BUS Report"
                      className="w-8 h-8 rounded flex items-center justify-center bg-[rgba(242,239,235,0.06)] hover:bg-amber-500/20 border border-[rgba(242,239,235,0.1)] hover:border-amber-500/40 text-amber-300 transition"
                    >
                      <Edit3 className="w-4 h-4" />
                    </button>
                  )}
                  {canDelete && (
                    <button
                      onClick={() => onDeleteItem(item)}
                      title="Hapus BUS Report"
                      className="w-8 h-8 rounded flex items-center justify-center bg-[rgba(242,239,235,0.06)] hover:bg-rose-500/20 border border-[rgba(242,239,235,0.1)] hover:border-rose-500/40 text-rose-400 transition"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  )}
                </div>
              </div>

              {/* Structured BUS Data Table Grid */}
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-2.5 text-xs font-mono">
                <div className="bg-[#111113] rounded p-2.5">
                  <span className="text-[10px] text-[rgba(242,239,235,0.5)] uppercase block">Component Section</span>
                  <span className="text-[#f2efeb] font-semibold">
                    {formatBusCodePair(item.componentSectionCode, item.componentSectionDesc) || '-'}
                  </span>
                </div>
                <div className="bg-[#111113] rounded p-2.5">
                  <span className="text-[10px] text-[rgba(242,239,235,0.5)] uppercase block">Sub Comp / Parts Group</span>
                  <span className="text-[#f2efeb] font-semibold">
                    {formatBusCodePair(item.subCompCode, item.subCompDesc) || '-'}
                  </span>
                </div>
                <div className="bg-[#111113] rounded p-2.5 sm:col-span-2 lg:col-span-1">
                  <span className="text-[10px] text-[#facc15] uppercase block">Symptom Code &amp; Desc</span>
                  <span className="text-[#f2efeb] font-semibold">
                    {formatBusCodePair(item.symptomCode, item.symptomDesc) || '-'}
                  </span>
                </div>
                <div className="bg-[#111113] rounded p-2.5">
                  <span className="text-[10px] text-rose-400 uppercase block">Failure Code</span>
                  <span className="text-[#f2efeb] font-semibold">
                    {formatBusCodePair(item.failureCode, item.failureDesc) || '-'}
                  </span>
                </div>
                <div className="bg-[#111113] rounded p-2.5">
                  <span className="text-[10px] text-sky-400 uppercase block">Diagnosis Code</span>
                  <span className="text-[#f2efeb] font-semibold">
                    {formatBusCodePair(item.diagnosisCode, item.diagnosisDesc) || '-'}
                  </span>
                </div>
                <div className="bg-[#111113] rounded p-2.5">
                  <span className="text-[10px] text-sky-300 uppercase block">Reason Code</span>
                  <span className="text-[#f2efeb] font-semibold">
                    {formatBusCodePair(item.reasonCode, item.reasonDesc) || '-'}
                  </span>
                </div>
                <div className="bg-[#111113] rounded p-2.5">
                  <span className="text-[10px] text-[rgba(242,239,235,0.5)] uppercase block">Finding Code</span>
                  <span className="text-[#f2efeb] font-semibold">
                    {formatBusCodePair(item.findingCode, item.findingDesc) || '-'}
                  </span>
                </div>
                <div className="bg-[#111113] rounded p-2.5">
                  <span className="text-[10px] text-[rgba(242,239,235,0.5)] uppercase block">Area Code</span>
                  <span className="text-[#f2efeb] font-semibold">
                    {formatBusCodePair(item.areaCode, item.areaDesc) || '-'}
                  </span>
                </div>
                <div className="bg-[#111113] rounded p-2.5">
                  <span className="text-[10px] text-emerald-400 uppercase block">Action Code</span>
                  <span className="text-emerald-300 font-bold">
                    {formatBusCodePair(item.actionCode, item.actionDesc) || '-'}
                  </span>
                </div>
              </div>

              {/* Problem Descriptions, Analysis Why 1-3, Action Repair & Part Number Causing Failure */}
              {(item.receivedProblemDescription ||
                item.actualProblemDescription ||
                item.operatorNote ||
                item.why1 ||
                item.why2 ||
                item.why3 ||
                item.actionRepair ||
                item.partNumberCausingFailure) && (
                <div className="bg-[#111113] border border-[rgba(242,239,235,0.08)] rounded p-3 space-y-2 text-xs font-mono">
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                    {item.receivedProblemDescription && (
                      <div>
                        <span className="text-[10px] text-[rgba(242,239,235,0.5)] uppercase block">
                          Received Problem Description
                        </span>
                        <span className="text-[#f2efeb]">{item.receivedProblemDescription}</span>
                      </div>
                    )}
                    {item.actualProblemDescription && (
                      <div>
                        <span className="text-[10px] text-[rgba(242,239,235,0.5)] uppercase block">
                          Actual Problem Description
                        </span>
                        <span className="text-[#f2efeb]">{item.actualProblemDescription}</span>
                      </div>
                    )}
                    {item.operatorNote && (
                      <div>
                        <span className="text-[10px] text-[rgba(242,239,235,0.5)] uppercase block">
                          Operator Note
                        </span>
                        <span className="text-[#f2efeb]">{item.operatorNote}</span>
                      </div>
                    )}
                    {item.partNumberCausingFailure && (
                      <div>
                        <span className="text-[10px] text-[#facc15] uppercase block">
                          Part Number Causing Failure
                        </span>
                        <span className="text-[#facc15] font-bold">{item.partNumberCausingFailure}</span>
                      </div>
                    )}
                  </div>

                  {(item.why1 || item.why2 || item.why3) && (
                    <div className="pt-2 border-t border-[rgba(242,239,235,0.08)] grid grid-cols-1 sm:grid-cols-3 gap-2">
                      <div>
                        <span className="text-[10px] text-sky-400 uppercase block">Why 1</span>
                        <span className="text-[#f2efeb]">{item.why1 || '-'}</span>
                      </div>
                      <div>
                        <span className="text-[10px] text-sky-400 uppercase block">Why 2</span>
                        <span className="text-[#f2efeb]">{item.why2 || '-'}</span>
                      </div>
                      <div>
                        <span className="text-[10px] text-sky-400 uppercase block">Why 3</span>
                        <span className="text-[#f2efeb]">{item.why3 || '-'}</span>
                      </div>
                    </div>
                  )}

                  {item.actionRepair && (
                    <div className="pt-2 border-t border-[rgba(242,239,235,0.08)]">
                      <span className="text-[10px] text-emerald-400 uppercase block">Action Repair</span>
                      <span className="text-[#f2efeb]">{item.actionRepair}</span>
                    </div>
                  )}
                </div>
              )}

              {(item.specialInstructionCode || item.catatanTambahan) && (
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5 text-xs font-mono">
                  {item.specialInstructionCode && (
                    <div className="bg-[#111113] rounded p-2.5 border border-[#facc15]/25">
                      <span className="text-[10px] text-[#facc15] uppercase block">Special Instruction</span>
                      <span className="text-[#f2efeb] font-bold">
                        {formatBusCodePair(item.specialInstructionCode, item.specialInstructionDesc || '')}
                      </span>
                    </div>
                  )}
                  {item.catatanTambahan && (
                    <div className="bg-[#111113] rounded p-2.5">
                      <span className="text-[10px] text-[rgba(242,239,235,0.5)] uppercase block">Catatan Tambahan</span>
                      <span className="text-[#f2efeb]">{item.catatanTambahan}</span>
                    </div>
                  )}
                </div>
              )}

              {/* Photos */}
              {photos.length > 0 && (
                <div className="flex items-center flex-wrap gap-2 pt-1">
                  <span className="text-[11px] font-mono text-[#facc15] flex items-center space-x-1 mr-1">
                    <Camera className="w-3.5 h-3.5" />
                    <span>Foto Problem ({photos.length}):</span>
                  </span>
                  {photos.map((pUrl, pIdx) => (
                    <button
                      key={pIdx}
                      type="button"
                      onClick={() =>
                        setPreviewPhoto({
                          urls: photos,
                          index: pIdx,
                          title: `Foto Problem ${item.codeUnit}`,
                        })
                      }
                      className="w-14 h-14 rounded overflow-hidden border border-[rgba(242,239,235,0.15)] hover:border-[#facc15] transition"
                    >
                      <img src={pUrl} alt={`Foto Problem ${pIdx + 1}`} loading="lazy" decoding="async" className="w-full h-full object-cover" />
                    </button>
                  ))}
                </div>
              )}
            </div>
          );
        })}

        {filtered.length === 0 && (
          <div className="text-center py-12 bg-[#18181b] rounded border border-[rgba(242,239,235,0.1)] space-y-3">
            <ClipboardCheck className="w-10 h-10 text-[rgba(242,239,235,0.3)] mx-auto" />
            <div>
              <p className="text-sm font-syne font-bold text-[#f2efeb]">
                {busList.length === 0 ? 'Belum ada data BUS Report' : 'Tidak ada BUS Report yang cocok dengan filter'}
              </p>
              <p className="text-xs font-mono text-[rgba(242,239,235,0.5)] mt-0.5">
                {busList.length === 0
                  ? 'Buat laporan BUS Report pertama untuk mencatat Component, Symptom, Failure, Diagnosis, Reason, Finding, Area & Action.'
                  : 'Coba ubah kata kunci pencarian, tanggal, atau filter unit.'}
              </p>
            </div>
            {canCreate && busList.length === 0 && (
              <button
                onClick={onOpenCreate}
                className="inline-flex items-center space-x-2 bg-[#facc15] hover:bg-[#fde047] text-[#111113] px-4 py-2 rounded font-mono font-black text-xs uppercase tracking-wider transition"
              >
                <Plus className="w-4 h-4" />
                <span>+ Buat BUS Report</span>
              </button>
            )}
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
