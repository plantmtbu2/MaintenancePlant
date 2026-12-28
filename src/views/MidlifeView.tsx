import React, { useState } from 'react';
import { CodeUnit, MidlifeItem } from '../types';
import {
  CalendarClock,
  Plus,
  Search,
  MessageSquare,
  Printer,
  Calendar,
  Edit3,
  Trash2,
  Camera,
  Eye,
  Users,
  Wrench,
} from 'lucide-react';
import { PhotoPreviewModal } from '../components/PhotoPreviewModal';
import { WhatsAppGroupShareModal } from '../components/WhatsAppGroupShareModal';
import { formatMidlifeWhatsApp, shareToWhatsApp } from '../utils/whatsappFormatter';

interface MidlifeViewProps {
  midlifeList: MidlifeItem[];
  units?: CodeUnit[];
  onOpenCreate: () => void;
  onEditItem: (item: MidlifeItem) => void;
  onDeleteItem: (item: MidlifeItem) => void;
  onUpdateStatus: (id: string, status: MidlifeItem['status']) => void;
  onPrintPreview: (item: MidlifeItem) => void;
  onViewItem?: (item: MidlifeItem) => void;
}

export const MidlifeView: React.FC<MidlifeViewProps> = ({
  midlifeList,
  onOpenCreate,
  onEditItem,
  onDeleteItem,
  onUpdateStatus,
  onPrintPreview,
  onViewItem,
}) => {
  const [searchTerm, setSearchTerm] = useState('');
  const [filterStatus, setFilterStatus] = useState<string>('ALL');
  const [filterUnit, setFilterUnit] = useState<string>('ALL');
  const [previewPhoto, setPreviewPhoto] = useState<{
    urls: string[];
    index?: number;
    title: string;
    subtitle?: string;
  } | null>(null);
  const [groupShareData, setGroupShareData] = useState<{ title: string; message: string; photoUrls: string[] } | null>(null);

  const availableUnits = Array.from(new Set(midlifeList.map(m => m.codeUnit).filter(Boolean)));

  const filtered = midlifeList.filter(item => {
    const q = searchTerm.toLowerCase();
    const matchesSearch =
      item.codeUnit.toLowerCase().includes(q) ||
      (item.mo || '').toLowerCase().includes(q) ||
      (item.reservasi || '').toLowerCase().includes(q) ||
      (item.componentActivity || '').toLowerCase().includes(q) ||
      (item.tanggalEksekusi || '').toLowerCase().includes(q) ||
      (item.pic || '').toLowerCase().includes(q);

    const matchesStatus = filterStatus === 'ALL' || item.status === filterStatus;
    const matchesUnit = filterUnit === 'ALL' || item.codeUnit === filterUnit;
    return matchesSearch && matchesStatus && matchesUnit;
  });

  const getStatusBadge = (status: MidlifeItem['status']) => {
    switch (status) {
      case 'OPEN':
        return 'bg-rose-500/10 text-rose-400 border-rose-500/30';
      case 'WAITING_PART':
        return 'bg-amber-500/10 text-amber-400 border-amber-500/30';
      case 'READY_TO_INSTALL':
        return 'bg-sky-500/10 text-sky-400 border-sky-500/30';
      case 'SCHEDULED':
        return 'bg-purple-500/10 text-purple-400 border-purple-500/30';
      case 'IN_PROGRESS':
        return 'bg-blue-500/10 text-blue-400 border-blue-500/30';
      case 'CLOSED':
        return 'bg-emerald-500/10 text-emerald-400 border-emerald-500/30';
      default:
        return 'bg-zinc-500/10 text-zinc-300 border-zinc-500/30';
    }
  };

  return (
    <div className="space-y-4 pb-20">
      {/* Industrial Toolbar */}
      <div className="bg-[#18181b] p-4 rounded border border-[rgba(242,239,235,0.1)] flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <span className="font-mono text-[10px] text-[rgba(242,239,235,0.5)] uppercase tracking-wider">
            Category:
          </span>
          <span className="font-syne font-extrabold text-base sm:text-lg text-[#f2efeb] tracking-tight ml-2 uppercase">
            MENU MIDLIFE KOMPONEN
          </span>
          <p className="text-xs text-[rgba(242,239,235,0.5)] font-mono mt-0.5">
            Pengelolaan MO, Reservasi, Component/Activity, Status, dan Tanggal Eksekusi terikat Code Unit
          </p>
        </div>

        <button
          onClick={onOpenCreate}
          className="bg-[#facc15] hover:bg-[#fde047] text-[#111113] border-none px-4 py-2.5 rounded font-mono font-black text-xs uppercase tracking-wider flex items-center justify-center space-x-2 transition active:scale-95 shadow-md shadow-[#facc15]/20 shrink-0"
        >
          <Plus className="w-4 h-4" />
          <span>+ Tambah Midlife</span>
        </button>
      </div>

      {/* Filter and Search */}
      <div className="space-y-2.5">
        <div className="flex flex-col sm:flex-row gap-2.5">
          <div className="relative flex-1">
            <Search className="w-4 h-4 text-[rgba(242,239,235,0.4)] absolute left-3 top-2.5" />
            <input
              type="text"
              value={searchTerm}
              onChange={e => setSearchTerm(e.target.value)}
              placeholder="FILTER MIDLIFE: Code Unit, MO, Reservasi, Component/Activity..."
              className="w-full bg-[#18181b] border border-[rgba(242,239,235,0.15)] hover:border-[rgba(242,239,235,0.25)] rounded pl-9 pr-3 py-2 text-xs font-mono text-[#f2efeb] placeholder-[rgba(242,239,235,0.4)] focus:border-[#facc15] outline-none transition"
            />
          </div>

          <div className="flex space-x-1.5 overflow-x-auto pb-1 sm:pb-0">
            {(['ALL', 'OPEN', 'WAITING_PART', 'READY_TO_INSTALL', 'SCHEDULED', 'IN_PROGRESS', 'CLOSED'] as const).map(st => (
              <button
                key={st}
                onClick={() => setFilterStatus(st)}
                className={`px-3 py-1.5 rounded text-[11px] font-mono font-bold uppercase whitespace-nowrap transition border ${
                  filterStatus === st
                    ? 'bg-[rgba(250,204,21,0.1)] text-[#facc15] border-[#facc15]'
                    : 'bg-[#18181b] text-[rgba(242,239,235,0.6)] border-[rgba(242,239,235,0.1)] hover:border-[rgba(242,239,235,0.25)]'
                }`}
              >
                {st === 'ALL'
                  ? 'Semua Status'
                  : st.replace(/_/g, ' ')}
              </button>
            ))}
          </div>
        </div>

        {/* Filter per Code Unit */}
        {availableUnits.length > 0 && (
          <div className="flex items-center space-x-1.5 overflow-x-auto pb-1 text-xs">
            <span className="text-[11px] text-[rgba(242,239,235,0.5)] font-mono uppercase shrink-0">Unit:</span>
            <button
              onClick={() => setFilterUnit('ALL')}
              className={`px-2.5 py-1 rounded text-[11px] font-mono font-bold whitespace-nowrap transition border ${
                filterUnit === 'ALL'
                  ? 'bg-[rgba(250,204,21,0.1)] text-[#facc15] border-[#facc15]'
                  : 'bg-[#18181b] text-[rgba(242,239,235,0.6)] border-[rgba(242,239,235,0.1)] hover:border-[rgba(242,239,235,0.25)]'
              }`}
            >
              Semua ({midlifeList.length})
            </button>
            {availableUnits.map(u => {
              const uCount = midlifeList.filter(m => m.codeUnit === u).length;
              return (
                <button
                  key={`ml-unit-${u}`}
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
      </div>

      {/* Midlife Items List */}
      <div className="space-y-3.5">
        {filtered.map((item, index) => (
          <div
            key={`${item.id}-${index}`}
            className="bg-[#18181b] border border-[rgba(242,239,235,0.1)] hover:border-[rgba(242,239,235,0.25)] rounded p-4 sm:p-5 space-y-3.5 transition shadow-sm"
          >
            {/* Top row */}
            <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-3">
              <div>
                <div className="flex flex-wrap items-center gap-2">
                  <h2 className="font-syne font-extrabold text-2xl tracking-tight text-[#f2efeb]">
                    {item.codeUnit}
                  </h2>
                  <span className="font-mono text-xs text-[#facc15] bg-[#facc15]/10 px-2 py-0.5 rounded border border-[#facc15]/30">
                    MO: {item.mo || '-'}
                  </span>
                  <span className={`font-mono text-[10px] font-bold px-2 py-0.5 rounded-full border ${getStatusBadge(item.status)}`}>
                    {item.status.replace(/_/g, ' ')}
                  </span>
                </div>
                <div className="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-[rgba(242,239,235,0.5)] mt-1 font-mono">
                  <span>ID: {item.id}</span>
                  <span>•</span>
                  <span className="text-[#facc15] font-bold">Reservasi: {item.reservasi || '-'}</span>
                  <span>•</span>
                  <span className="text-sky-300 font-semibold">Eksekusi: {item.tanggalEksekusi || '-'}</span>
                </div>
              </div>

              {/* Actions */}
              <div className="flex items-center space-x-1.5 shrink-0">
                {onViewItem && (
                  <button
                    onClick={() => onViewItem(item)}
                    title="Lihat Detail Midlife"
                    className="w-8 h-8 rounded flex items-center justify-center bg-[rgba(242,239,235,0.06)] hover:bg-sky-500/20 border border-[rgba(242,239,235,0.1)] hover:border-sky-500/40 text-sky-400 transition"
                  >
                    <Eye className="w-4 h-4" />
                  </button>
                )}
                <button
                  onClick={() => {
                    const allPhotos = item.photoUrls && item.photoUrls.length > 0 ? item.photoUrls : (item.photoUrl ? [item.photoUrl] : []);
                    shareToWhatsApp(formatMidlifeWhatsApp(item), {
                      photoUrls: allPhotos,
                      title: `Midlife ${item.id} - ${item.codeUnit}`,
                    });
                  }}
                  title="Share ke WhatsApp"
                  className="w-8 h-8 rounded flex items-center justify-center bg-[rgba(242,239,235,0.06)] hover:bg-emerald-500/20 border border-[rgba(242,239,235,0.1)] hover:border-emerald-500/40 text-emerald-400 transition"
                >
                  <MessageSquare className="w-4 h-4" />
                </button>
                <button
                  onClick={() => {
                    const allPhotos = item.photoUrls && item.photoUrls.length > 0 ? item.photoUrls : (item.photoUrl ? [item.photoUrl] : []);
                    setGroupShareData({
                      title: `Midlife ${item.id} - ${item.codeUnit}`,
                      message: formatMidlifeWhatsApp(item),
                      photoUrls: allPhotos,
                    });
                  }}
                  title="Share Langsung ke Group WhatsApp"
                  className="w-8 h-8 rounded flex items-center justify-center bg-emerald-600/20 hover:bg-emerald-600/35 border border-emerald-500/35 text-emerald-300 transition"
                >
                  <Users className="w-4 h-4" />
                </button>
                <button
                  onClick={() => onPrintPreview(item)}
                  title="Cetak PDF / Print"
                  className="w-8 h-8 rounded flex items-center justify-center bg-[rgba(242,239,235,0.06)] hover:bg-[#facc15]/20 border border-[rgba(242,239,235,0.1)] hover:border-[#facc15]/40 text-[#facc15] transition"
                >
                  <Printer className="w-4 h-4" />
                </button>
                <button
                  onClick={() => onEditItem(item)}
                  title="Edit midlife ini"
                  className="w-8 h-8 rounded flex items-center justify-center bg-[rgba(242,239,235,0.06)] hover:bg-amber-500/20 border border-[rgba(242,239,235,0.1)] hover:border-amber-500/40 text-amber-300 transition"
                >
                  <Edit3 className="w-4 h-4" />
                </button>
                <button
                  onClick={() => onDeleteItem(item)}
                  title="Hapus midlife ini"
                  className="w-8 h-8 rounded flex items-center justify-center bg-[rgba(242,239,235,0.06)] hover:bg-rose-500/20 border border-[rgba(242,239,235,0.1)] hover:border-rose-500/40 text-rose-400 transition"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            </div>

            {/* Component / Activity */}
            <div className="bg-[#111113] rounded p-3 border border-[rgba(242,239,235,0.1)] text-xs text-[#f2efeb]">
              <div className="flex items-center space-x-1.5 font-mono text-[10px] text-[#facc15] font-bold uppercase tracking-wider mb-1">
                <Wrench className="w-3.5 h-3.5" />
                <span>Component / Activity:</span>
              </div>
              <p className="leading-relaxed whitespace-pre-line">{item.componentActivity}</p>
              {item.catatanTambahan && (
                <p className="mt-1.5 pt-1.5 border-t border-[rgba(242,239,235,0.08)] text-[11px] font-mono text-[rgba(242,239,235,0.65)]">
                  Catatan: {item.catatanTambahan}
                </p>
              )}
            </div>

            {/* Photos if attached */}
            {(() => {
              const photos = item.photoUrls && item.photoUrls.length > 0 ? item.photoUrls : (item.photoUrl ? [item.photoUrl] : []);
              if (photos.length === 0) return null;

              return (
                <div className="bg-[#111113] p-2.5 rounded border border-[rgba(242,239,235,0.1)] space-y-2">
                  <div className="flex items-center justify-between text-xs">
                    <div className="flex items-center space-x-1.5 text-[rgba(242,239,235,0.8)] font-mono font-bold text-[11px] uppercase">
                      <Camera className="w-3.5 h-3.5 text-[#facc15]" />
                      <span>Foto Dokumentasi Midlife ({photos.length} Foto)</span>
                    </div>
                  </div>
                  <div className="flex flex-wrap gap-2">
                    {photos.map((pUrl, pIdx) => (
                      <button
                        key={`${item.id}-photo-${pIdx}`}
                        type="button"
                        onClick={() =>
                          setPreviewPhoto({
                            urls: photos,
                            index: pIdx,
                            title: `Midlife: ${item.codeUnit} - ${item.mo || ''}`,
                            subtitle: item.componentActivity,
                          })
                        }
                        className="relative group w-16 h-16 sm:w-20 sm:h-20 rounded overflow-hidden border border-[rgba(242,239,235,0.15)] hover:border-[#facc15] transition"
                      >
                        <img
                          src={pUrl}
                          alt={`Midlife ${pIdx + 1}`}
                          className="w-full h-full object-cover group-hover:scale-110 transition duration-200"
                        />
                        <span className="absolute bottom-0 right-0 bg-[#111113]/90 text-[#facc15] font-mono text-[9px] font-bold px-1 rounded-tl">
                          #{pIdx + 1}
                        </span>
                      </button>
                    ))}
                  </div>
                </div>
              );
            })()}

            {/* Bottom: Tanggal Eksekusi, PIC & Inline Status Changer */}
            <div className="flex flex-wrap items-center justify-between gap-2 pt-2 border-t border-[rgba(242,239,235,0.1)] text-xs text-[rgba(242,239,235,0.5)] font-mono">
              <div className="flex flex-wrap items-center gap-x-3 gap-y-1">
                <span className="flex items-center space-x-1">
                  <Calendar className="w-3.5 h-3.5 text-[#facc15]" />
                  <span>Eksekusi: <strong className="text-[#f2efeb]">{item.tanggalEksekusi || '-'}</strong></span>
                </span>
                {item.pic && (
                  <span>PIC: <strong className="text-[#f2efeb]">{item.pic}</strong></span>
                )}
              </div>

              <div className="flex items-center space-x-1.5">
                <span className="text-[10px] text-[rgba(242,239,235,0.5)] uppercase">Ubah Status:</span>
                <select
                  value={item.status}
                  onChange={e => onUpdateStatus(item.id, e.target.value as MidlifeItem['status'])}
                  className="bg-[#111113] border border-[rgba(242,239,235,0.2)] text-[#f2efeb] text-[10px] font-mono font-bold rounded px-2 py-1 outline-none focus:border-[#facc15]"
                >
                  <option value="OPEN">OPEN</option>
                  <option value="WAITING_PART">WAITING PART</option>
                  <option value="READY_TO_INSTALL">READY TO INSTALL</option>
                  <option value="SCHEDULED">SCHEDULED</option>
                  <option value="IN_PROGRESS">IN PROGRESS</option>
                  <option value="CLOSED">CLOSED</option>
                </select>
              </div>
            </div>
          </div>
        ))}

        {filtered.length === 0 && (
          <div className="text-center py-12 bg-[#18181b] rounded border border-[rgba(242,239,235,0.1)]">
            <CalendarClock className="w-10 h-10 text-[rgba(242,239,235,0.3)] mx-auto mb-2" />
            <p className="text-sm font-syne font-bold text-[#f2efeb]">Belum ada data Midlife</p>
            <p className="text-xs font-mono text-[rgba(242,239,235,0.5)] mt-0.5">
              Klik "+ Tambah Midlife" untuk mencatat jadwal midlife komponen, MO, reservasi, status & tanggal eksekusi.
            </p>
          </div>
        )}
      </div>

      {previewPhoto && (
        <PhotoPreviewModal
          isOpen={true}
          onClose={() => setPreviewPhoto(null)}
          photoUrl={previewPhoto.urls[previewPhoto.index || 0]}
          photoUrls={previewPhoto.urls}
          initialIndex={previewPhoto.index || 0}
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
