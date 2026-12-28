import React, { useState, useEffect, useRef } from 'react';
import { CodeUnit, MidlifeItem } from '../types';
import { CodeUnitSelector } from './CodeUnitSelector';
import { PhotoUploader } from './PhotoUploader';
import { PhotoPreviewModal } from './PhotoPreviewModal';
import {
  X,
  CalendarClock,
  Save,
  MessageSquare,
  CheckCircle,
  Camera,
  Users,
} from 'lucide-react';
import { WhatsAppGroupShareModal } from './WhatsAppGroupShareModal';
import { formatMidlifeWhatsApp, shareToWhatsApp } from '../utils/whatsappFormatter';
import { formatDateDDMMYYYY, formatDateForInput } from '../utils/dateUtils';
import { getVaultPhotos, readVaultPhotosAsync } from '../services/photoStorageService';
import { getAppSettings } from '../services/settingsService';

interface MidlifeModalProps {
  isOpen: boolean;
  onClose: () => void;
  units: CodeUnit[];
  onSave: (item: MidlifeItem) => Promise<void>;
  initialCodeUnit?: string;
  itemToEdit?: MidlifeItem | null;
}

export const MidlifeModal: React.FC<MidlifeModalProps> = ({
  isOpen,
  onClose,
  units,
  onSave,
  initialCodeUnit = '',
  itemToEdit = null,
}) => {
  const [codeUnit, setCodeUnit] = useState(initialCodeUnit);
  const [mo, setMo] = useState('');
  const [reservasi, setReservasi] = useState('');
  const [componentActivity, setComponentActivity] = useState('');
  const [status, setStatus] = useState<MidlifeItem['status']>('OPEN');
  const [tanggalEksekusi, setTanggalEksekusi] = useState(new Date().toISOString().slice(0, 10));
  const [pic, setPic] = useState('');
  const [catatanTambahan, setCatatanTambahan] = useState('');
  const [photoUrls, setPhotoUrls] = useState<string[]>([]);
  const [photoUrl, setPhotoUrl] = useState<string | undefined>(itemToEdit?.photoUrl);
  const [previewPhoto, setPreviewPhoto] = useState<{
    urls: string[];
    index: number;
    title: string;
    subtitle?: string;
  } | null>(null);

  const [isSubmitting, setIsSubmitting] = useState(false);
  const [savedItem, setSavedItem] = useState<MidlifeItem | null>(null);
  const [groupShareData, setGroupShareData] = useState<{ title: string; message: string; photoUrls: string[] } | null>(null);
  const [formError, setFormError] = useState<string | null>(null);

  const initializedSessionKeyRef = useRef<string | null>(null);
  const hasUserEditedPhotosRef = useRef<boolean>(false);

  useEffect(() => {
    setFormError(null);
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
      setMo(itemToEdit.mo || '');
      setReservasi(itemToEdit.reservasi || '');
      setComponentActivity(itemToEdit.componentActivity || '');
      setStatus(itemToEdit.status || 'OPEN');
      setTanggalEksekusi(formatDateForInput(itemToEdit.tanggalEksekusi));
      setPic(itemToEdit.pic || '');
      setCatatanTambahan(itemToEdit.catatanTambahan || '');

      const directPhotos = (
        itemToEdit.photoUrls && itemToEdit.photoUrls.length > 0
          ? itemToEdit.photoUrls
          : itemToEdit.photoUrl
          ? [itemToEdit.photoUrl]
          : []
      ).filter(Boolean);
      const vaultPhotos = getVaultPhotos('MIDLIFE', itemToEdit.id) || [];
      const existingPhotos = directPhotos.length > 0 ? [...directPhotos] : [...vaultPhotos];
      setPhotoUrls(existingPhotos);
      setPhotoUrl(existingPhotos[0] || undefined);

      if (existingPhotos.length === 0) {
        const targetId = itemToEdit.id;
        void readVaultPhotosAsync('MIDLIFE', targetId).then(dbPhotos => {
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
      const ops = getAppSettings().operations;
      setCodeUnit(initialCodeUnit || '');
      setMo('');
      setReservasi('');
      setComponentActivity('');
      setStatus(ops.defaultMidlifeStatus || 'OPEN');
      setTanggalEksekusi(new Date().toISOString().slice(0, 10));
      setPic('');
      setCatatanTambahan('');
      setPhotoUrls([]);
      setPhotoUrl(undefined);
      setSavedItem(null);
    }
  }, [itemToEdit, initialCodeUnit, isOpen]);

  if (!isOpen) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!codeUnit) {
      setFormError('Pilih Code Unit terlebih dahulu.');
      return;
    }
    if (!componentActivity.trim()) {
      setFormError('Mohon isi Component / Activity.');
      return;
    }
    if (!tanggalEksekusi) {
      setFormError('Mohon pilih Tanggal Eksekusi.');
      return;
    }
    setFormError(null);

    try {
      setIsSubmitting(true);
      const formattedDate = formatDateDDMMYYYY(tanggalEksekusi);
      const cleanCodeUnit = codeUnit.trim().toUpperCase();
      const cleanMo = mo.trim();
      const generatedId = itemToEdit
        ? itemToEdit.id
        : cleanMo && cleanMo !== '-'
        ? `ML-${cleanCodeUnit}-${cleanMo.replace(/\s+/g, '_')}-${Date.now().toString().slice(-4)}`
        : `ML-${cleanCodeUnit}-${Date.now().toString().slice(-4)}`;

      const normalizedPhotos = (
        photoUrls && photoUrls.length > 0
          ? photoUrls
          : photoUrl
          ? [photoUrl]
          : []
      ).filter(Boolean);

      const item: MidlifeItem = {
        id: generatedId,
        codeUnit: cleanCodeUnit,
        mo: cleanMo || '-',
        reservasi: reservasi.trim() || '-',
        componentActivity: componentActivity.trim(),
        status,
        tanggalEksekusi: formattedDate,
        pic: pic.trim() || undefined,
        catatanTambahan: catatanTambahan.trim() || undefined,
        photoUrls: normalizedPhotos,
        photoUrl: normalizedPhotos.length > 0 ? normalizedPhotos[0] : undefined,
        syncedToSheets: true,
        createdAt: itemToEdit ? itemToEdit.createdAt : new Date().toISOString(),
      };

      await onSave(item);
      setSavedItem(item);
    } catch (err: any) {
      setFormError(err.message || 'Gagal menyimpan data Midlife');
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleReset = () => {
    setSavedItem(null);
    onClose();
  };

  return (
    <div className="fixed inset-0 z-[60] flex items-center justify-center p-3 sm:p-4 bg-slate-950/80 backdrop-blur-sm animate-fade-in">
      <div className="bg-slate-900 border border-slate-800 rounded-2xl w-full max-w-xl overflow-hidden shadow-2xl flex flex-col max-h-[90vh]">
        {/* Header */}
        <div className="px-5 py-4 border-b border-slate-800 flex items-center justify-between bg-slate-900/60 shrink-0">
          <div className="flex items-center space-x-2.5">
            <div className="p-2 bg-amber-500/10 text-amber-400 rounded-lg border border-amber-500/20">
              <CalendarClock className="w-5 h-5" />
            </div>
            <div>
              <h2 className="text-base font-bold text-white">
                {itemToEdit ? 'Edit Data Midlife' : 'Input Data Midlife'}
              </h2>
              <p className="text-xs text-slate-400">
                {itemToEdit ? `Mengubah midlife ${itemToEdit.id}` : 'Pencatatan jadwal midlife komponen, MO, reservasi & eksekusi'}
              </p>
            </div>
          </div>
          <button
            onClick={handleReset}
            className="p-1 text-slate-400 hover:text-white rounded-lg hover:bg-slate-800 transition"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Content */}
        <div className="p-4 sm:p-5 overflow-y-auto space-y-4 flex-1 text-xs">
          {savedItem ? (
            <div className="p-5 text-center space-y-4">
              <div className="w-14 h-14 bg-emerald-500/20 text-emerald-400 rounded-full flex items-center justify-center mx-auto border border-emerald-500/30">
                <CheckCircle className="w-8 h-8" />
              </div>
              <div>
                <h3 className="text-base font-bold text-white">
                  {itemToEdit ? 'Data Midlife Berhasil Diperbarui!' : 'Data Midlife Berhasil Disimpan!'}
                </h3>
                <p className="text-xs text-slate-300 mt-1">
                  ID: <strong className="text-amber-400">{savedItem.id}</strong> | Unit: {savedItem.codeUnit} | MO: {savedItem.mo}
                </p>
                <p className="text-[11px] text-slate-400 mt-0.5">
                  Tersimpan di perangkat & otomatis disinkronkan ke Google Sheet tab Midlife.
                </p>
              </div>

              {((savedItem.photoUrls && savedItem.photoUrls.length > 0) || savedItem.photoUrl) && (
                <div className="pt-2">
                  <span className="text-[11px] font-semibold text-slate-300 block mb-2">
                    Foto Dokumentasi ({savedItem.photoUrls?.length || 1} Foto):
                  </span>
                  <div className="flex flex-wrap items-center justify-center gap-2 max-w-md mx-auto">
                    {(savedItem.photoUrls || [savedItem.photoUrl!]).map((url, idx) => (
                      <button
                        key={idx}
                        type="button"
                        onClick={() =>
                          setPreviewPhoto({
                            urls: savedItem.photoUrls || [savedItem.photoUrl!],
                            index: idx,
                            title: `Midlife: ${savedItem.codeUnit}`,
                            subtitle: savedItem.componentActivity,
                          })
                        }
                        className="relative group rounded-xl overflow-hidden border border-slate-700 h-20 w-24 bg-slate-950 shadow-md"
                      >
                        <img
                          src={url}
                          alt={`Foto Midlife ${idx + 1}`}
                          className="w-full h-full object-cover group-hover:scale-105 transition"
                        />
                        <div className="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 flex items-center justify-center transition text-white text-[10px] font-semibold space-x-1">
                          <Camera className="w-3.5 h-3.5" />
                          <span>#{idx + 1}</span>
                        </div>
                      </button>
                    ))}
                  </div>
                </div>
              )}

              {/* Action Buttons */}
              <div className="pt-3 grid grid-cols-1 sm:grid-cols-2 gap-2.5 max-w-md mx-auto">
                <button
                  type="button"
                  onClick={() =>
                    shareToWhatsApp(
                      formatMidlifeWhatsApp(savedItem),
                      {
                        photoUrls: savedItem.photoUrls || (savedItem.photoUrl ? [savedItem.photoUrl] : []),
                        title: `Laporan Midlife ${savedItem.codeUnit}`,
                      }
                    )
                  }
                  className="w-full py-2.5 px-3 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl text-xs font-bold flex items-center justify-center space-x-2 shadow-lg shadow-emerald-600/20 active:scale-95 transition"
                >
                  <MessageSquare className="w-4 h-4" />
                  <span>Kirim via WhatsApp</span>
                </button>

                <button
                  type="button"
                  onClick={() =>
                    setGroupShareData({
                      title: `Laporan Midlife ${savedItem.codeUnit}`,
                      message: formatMidlifeWhatsApp(savedItem),
                      photoUrls: savedItem.photoUrls || (savedItem.photoUrl ? [savedItem.photoUrl] : []),
                    })
                  }
                  className="w-full py-2.5 px-3 bg-teal-600 hover:bg-teal-500 text-white rounded-xl text-xs font-bold flex items-center justify-center space-x-2 shadow-lg shadow-teal-600/20 active:scale-95 transition"
                >
                  <Users className="w-4 h-4" />
                  <span>Share Group WA</span>
                </button>
              </div>

              <div className="pt-3 border-t border-slate-800">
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
            <form id="midlife-form" onSubmit={handleSubmit} className="space-y-3.5">
              {formError && (
                <div className="p-3 bg-rose-500/15 border border-rose-500/30 rounded-xl text-rose-300 text-xs font-semibold">
                  {formError}
                </div>
              )}

              <CodeUnitSelector
                units={units}
                selectedCodeUnit={codeUnit}
                onChange={u => setCodeUnit(u ? u.codeUnit : '')}
              />

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label className="block text-slate-300 font-semibold mb-1">MO</label>
                  <input
                    type="text"
                    value={mo}
                    onChange={e => setMo(e.target.value)}
                    placeholder="Contoh: 1178678 / MO-ML-001"
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none uppercase"
                  />
                </div>

                <div>
                  <label className="block text-slate-300 font-semibold mb-1">Reservasi</label>
                  <input
                    type="text"
                    value={reservasi}
                    onChange={e => setReservasi(e.target.value)}
                    placeholder="Contoh: 1625973"
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white font-mono focus:border-amber-400 outline-none uppercase"
                  />
                </div>
              </div>

              <div>
                <label className="block text-slate-300 font-semibold mb-1">Component / Activity *</label>
                <textarea
                  required
                  rows={3}
                  value={componentActivity}
                  onChange={e => setComponentActivity(e.target.value)}
                  placeholder="Contoh: Midlife Cylinder Hoist LH/RH, Overhaul Transmission, Penggantian Final Drive..."
                  className="w-full bg-slate-800 border border-slate-700 rounded-xl p-3 text-white focus:border-amber-400 outline-none resize-none"
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label className="block text-slate-300 font-semibold mb-1">Status *</label>
                  <select
                    value={status}
                    onChange={e => setStatus(e.target.value as MidlifeItem['status'])}
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-2.5 py-2 text-white focus:border-amber-400 outline-none"
                  >
                    <option value="OPEN">OPEN</option>
                    <option value="WAITING_PART">WAITING PART</option>
                    <option value="READY_TO_INSTALL">READY TO INSTALL</option>
                    <option value="SCHEDULED">SCHEDULED</option>
                    <option value="IN_PROGRESS">IN PROGRESS</option>
                    <option value="CLOSED">CLOSED</option>
                  </select>
                </div>

                <div>
                  <label className="block text-slate-300 font-semibold mb-1">Tanggal Eksekusi *</label>
                  <input
                    type="date"
                    required
                    value={tanggalEksekusi}
                    onChange={e => setTanggalEksekusi(e.target.value)}
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-2.5 py-2 text-white focus:border-amber-400 outline-none"
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label className="block text-slate-300 font-semibold mb-1">PIC / Mekanik (Opsional)</label>
                  <input
                    type="text"
                    value={pic}
                    onChange={e => setPic(e.target.value)}
                    placeholder="Nama PIC penanggung jawab"
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white focus:border-amber-400 outline-none"
                  />
                </div>

                <div>
                  <label className="block text-slate-300 font-semibold mb-1">Catatan Tambahan (Opsional)</label>
                  <input
                    type="text"
                    value={catatanTambahan}
                    onChange={e => setCatatanTambahan(e.target.value)}
                    placeholder="Catatan persiapan part / lokasi bay"
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-white focus:border-amber-400 outline-none"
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
                label="Foto Dokumentasi Midlife (Opsional)"
                description="Ambil foto komponen midlife atau progres pengerjaan dari kamera / galeri"
                onPreviewFullscreen={(url, idx, all) =>
                  setPreviewPhoto({
                    urls: all || [url],
                    index: idx || 0,
                    title: `Foto Midlife: ${codeUnit || 'Unit'}`,
                    subtitle: componentActivity || 'Midlife Komponen',
                  })
                }
              />
            </form>
          )}
        </div>

        {/* Footer */}
        {!savedItem && (
          <div className="px-5 py-3.5 border-t border-slate-800 bg-slate-900/80 flex items-center justify-between shrink-0">
            <button
              type="button"
              onClick={handleReset}
              className="px-3 py-2 text-xs text-slate-400 hover:text-white"
            >
              Batal
            </button>
            <button
              type="submit"
              form="midlife-form"
              disabled={isSubmitting}
              className="py-2.5 px-5 bg-amber-500 hover:bg-amber-400 active:scale-95 text-slate-950 font-bold rounded-xl text-xs flex items-center space-x-2 transition shadow-lg shadow-amber-500/20"
            >
              <Save className="w-4 h-4" />
              <span>
                {isSubmitting
                  ? 'Menyimpan...'
                  : itemToEdit
                  ? 'Simpan Perubahan & Sync Sheet'
                  : 'Simpan Midlife & Sync Sheet'}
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
