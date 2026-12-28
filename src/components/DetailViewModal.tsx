import React, { useState } from 'react';
import {
  X,
  Printer,
  Camera,
  CheckCircle2,
  AlertTriangle,
  XCircle,
  Clock,
  Gauge,
  User,
  ShieldCheck,
  AlertOctagon,
  Wrench,
  Package,
  Calendar,
  MapPin,
  Tag,
  Edit3,
  Eye,
  FileText,
  Truck,
  Tractor,
  FileWarning,
  MessageSquare,
  Users,
  ClipboardList,
  ClipboardCheck,
  CalendarClock,
} from 'lucide-react';
import { BacklogItem, MidlifeItem, AddActivityItem } from '../types';
import { formatBusCodePair } from '../constants/busCodes';
import { PhotoPreviewModal } from './PhotoPreviewModal';
import { WhatsAppGroupShareModal } from './WhatsAppGroupShareModal';
import {
  formatDailyRigidWhatsApp,
  formatDailyArticWhatsApp,
  formatBAPWhatsApp,
  formatBacklogWhatsApp,
  formatMidlifeWhatsApp,
  formatActivityWhatsApp,
  formatMolWhatsApp,
  formatBusWhatsApp,
  shareToWhatsApp,
  getUnitBacklogAndActivityPhotos,
} from '../utils/whatsappFormatter';

interface DetailViewModalProps {
  isOpen: boolean;
  onClose: () => void;
  title: string;
  subtitle?: string;
  data: any;
  type: 'RIGID' | 'ARTIC' | 'BAP' | 'BACKLOG' | 'MIDLIFE' | 'ACTIVITY' | 'MOL' | 'BUS' | 'UNIT';
  onPrint?: () => void;
  onEdit?: () => void;
  onOpenPhotoPreview?: (urls: string[], index: number) => void;
  allBacklogs?: BacklogItem[];
  allMidlife?: MidlifeItem[];
  allActivities?: AddActivityItem[];
  onOpenEditBacklog?: (item: BacklogItem) => void;
  onEditBacklog?: (item: BacklogItem) => void;
  onViewBacklog?: (item: BacklogItem) => void;
  onOpenEditMidlife?: (item: MidlifeItem) => void;
  onEditMidlife?: (item: MidlifeItem) => void;
  onViewMidlife?: (item: MidlifeItem) => void;
}

export const DetailViewModal: React.FC<DetailViewModalProps> = ({
  isOpen,
  onClose,
  title,
  subtitle,
  data,
  type,
  onPrint,
  onEdit,
  onOpenPhotoPreview,
  allBacklogs = [],
  allMidlife = [],
  allActivities = [],
  onOpenEditBacklog,
  onEditBacklog,
  onViewBacklog,
  onOpenEditMidlife,
  onEditMidlife,
  onViewMidlife,
}) => {
  const [previewPhoto, setPreviewPhoto] = useState<{ urls: string[]; index: number } | null>(null);
  const [groupShareData, setGroupShareData] = useState<{ title: string; message: string; photoUrls: string[] } | null>(null);

  const handleEditBacklog = onOpenEditBacklog || onEditBacklog;
  const handleEditMidlife = onOpenEditMidlife || onEditMidlife;
  if (!isOpen || !data) return null;

  const photos: string[] =
    data.photoUrls && data.photoUrls.length > 0
      ? data.photoUrls
      : data.photoUrl
      ? [data.photoUrl]
      : [];

  const unitCode = data.codeUnit || data.cn || data.id || '';
  const linkedBacklogs = unitCode
    ? allBacklogs.filter(
        b => b.codeUnit && b.codeUnit.trim().toUpperCase() === unitCode.trim().toUpperCase()
      )
    : [];

  const linkedMidlife = unitCode
    ? allMidlife.filter(
        m => m.codeUnit && m.codeUnit.trim().toUpperCase() === unitCode.trim().toUpperCase()
      )
    : [];

  const linkedActivities = unitCode
    ? allActivities.filter(
        a => a.codeUnit && a.codeUnit.trim().toUpperCase() === unitCode.trim().toUpperCase()
      )
    : [];

  const displayPhotos: string[] =
    type === 'RIGID' || type === 'ARTIC'
      ? getUnitBacklogAndActivityPhotos(unitCode, linkedBacklogs, linkedActivities, linkedMidlife)
      : photos;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-3 sm:p-4 bg-black/80 backdrop-blur-sm animate-fade-in">
      <div className="bg-[#18181b] border border-[rgba(242,239,235,0.15)] rounded w-full max-w-3xl overflow-hidden shadow-2xl flex flex-col max-h-[92vh]">
        {/* Header */}
        <div className="px-5 py-4 border-b border-[rgba(242,239,235,0.1)] flex items-center justify-between bg-[#18181b] shrink-0">
          <div className="flex items-center space-x-3">
            <div className="p-2 rounded bg-[rgba(250,204,21,0.1)] text-[#facc15] border border-[#facc15]/30">
              {type === 'RIGID' ? (
                <Truck className="w-5 h-5" />
              ) : type === 'ARTIC' ? (
                <Tractor className="w-5 h-5" />
              ) : type === 'BAP' ? (
                <FileWarning className="w-5 h-5" />
              ) : type === 'BACKLOG' ? (
                <AlertOctagon className="w-5 h-5" />
              ) : type === 'MIDLIFE' ? (
                <CalendarClock className="w-5 h-5" />
              ) : type === 'ACTIVITY' ? (
                <Wrench className="w-5 h-5" />
              ) : type === 'MOL' ? (
                <ClipboardList className="w-5 h-5" />
              ) : type === 'BUS' ? (
                <ClipboardCheck className="w-5 h-5" />
              ) : (
                <Gauge className="w-5 h-5" />
              )}
            </div>
            <div>
              <div className="flex items-center space-x-2">
                <h2 className="text-base sm:text-lg font-syne font-extrabold uppercase text-[#f2efeb]">{title}</h2>
                <span className="text-[10px] font-mono px-2 py-0.5 rounded bg-[rgba(250,204,21,0.1)] text-[#facc15] border border-[#facc15]/30 font-bold">
                  {data.id || data.codeUnit || data.cn}
                </span>
              </div>
              {subtitle && <p className="text-xs font-mono text-[rgba(242,239,235,0.5)] mt-0.5">{subtitle}</p>}
            </div>
          </div>
          <button
            onClick={onClose}
            className="w-8 h-8 rounded flex items-center justify-center text-[rgba(242,239,235,0.6)] hover:text-[#f2efeb] hover:bg-[rgba(242,239,235,0.1)] transition"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Content Body */}
        <div className="p-4 sm:p-6 overflow-y-auto space-y-4 flex-1 text-xs text-[#f2efeb]">
          {/* Metadata Grid */}
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 bg-[#111113] p-3.5 rounded border border-[rgba(242,239,235,0.1)]">
            <div>
              <span className="text-slate-400 text-[10px] block uppercase font-semibold">
                {type === 'MOL' ? 'CN (Code Unit)' : 'Code Unit'}
              </span>
              <strong className="text-white text-sm font-mono tracking-wide">{data.codeUnit || data.cn || data.id || '-'}</strong>
            </div>

            <div>
              <span className="text-slate-400 text-[10px] block uppercase font-semibold">
                {type === 'MOL' ? 'NOTIF / MO' : 'EGI / Brand'}
              </span>
              <span className="text-slate-200 font-semibold font-mono">
                {type === 'MOL'
                  ? (data.notifMo || '-')
                  : type === 'BUS'
                  ? (data.woMo || '-')
                  : (data.egi || data.brand || data.tipeAlat || '-')}
              </span>
            </div>

            <div>
              <span className="text-slate-400 text-[10px] block uppercase font-semibold">Status</span>
              <span
                className={`font-bold px-2.5 py-0.5 rounded text-[11px] inline-block mt-0.5 border ${
                  data.status === 'RUNNING' || data.status === 'READY' || data.status === 'DONE' || data.status === 'CLOSED'
                    ? 'bg-emerald-500/20 text-emerald-300 border-emerald-500/30'
                    : data.status === 'BREAKDOWN' || data.status === 'OPEN' || data.status === 'WAITING_PART'
                    ? 'bg-rose-500/20 text-rose-300 border-rose-500/30'
                    : 'bg-amber-500/20 text-amber-300 border-amber-500/30'
                }`}
              >
                {data.status || data.statusUnit || (type === 'MOL' ? 'MECHANIC ORDER LIST' : type === 'BUS' ? 'BUS REPORT' : 'ACTIVE')}
              </span>
            </div>

            {(data.tanggal || data.tanggalTemuan || data.tanggalEksekusi || data.date) && (
              <div>
                <span className="text-slate-400 text-[10px] block uppercase font-semibold">
                  {type === 'MIDLIFE' ? 'Tanggal Eksekusi' : 'Tanggal'}
                </span>
                <span className="font-mono text-slate-200">
                  {data.tanggal || data.tanggalTemuan || data.tanggalEksekusi || data.date}
                </span>
              </div>
            )}

            {(data.startTime || data.jam) && (
              <div>
                <span className="text-slate-400 text-[10px] block uppercase font-semibold">Waktu / Durasi</span>
                <span className="font-mono text-slate-200">
                  {data.startTime ? `${data.startTime} - ${data.finishTime || ''} (${data.totalJam || ''})` : data.jam}
                </span>
              </div>
            )}

            {(data.hmUnit !== undefined || data.hm !== undefined || data.currentHm !== undefined) && (
              <div>
                <span className="text-slate-400 text-[10px] block uppercase font-semibold">Hour Meter (HM)</span>
                <span className="font-mono font-bold text-amber-400">
                  {Number(data.hmUnit ?? data.hm ?? data.currentHm ?? 0).toLocaleString()} HM
                </span>
              </div>
            )}

            {data.picMekanik && (
              <div>
                <span className="text-slate-400 text-[10px] block uppercase font-semibold">PIC Mekanik</span>
                <span className="text-slate-200">{data.picMekanik}</span>
              </div>
            )}

            {data.pic && (
              <div>
                <span className="text-slate-400 text-[10px] block uppercase font-semibold">PIC</span>
                <span className="text-slate-200">{data.pic}</span>
              </div>
            )}

            {data.divalidasiOleh && (
              <div>
                <span className="text-slate-400 text-[10px] block uppercase font-semibold">Divalidasi Oleh</span>
                <span className="text-slate-200">{data.divalidasiOleh}</span>
              </div>
            )}

            {data.mo && (
              <div>
                <span className="text-slate-400 text-[10px] block uppercase font-semibold">No Maintenance Order (MO)</span>
                <span className="font-mono text-amber-400 font-bold">{data.mo}</span>
              </div>
            )}

            {data.reservasi && (
              <div>
                <span className="text-slate-400 text-[10px] block uppercase font-semibold">Reservasi</span>
                <span className="font-mono text-sky-400 font-bold">{data.reservasi}</span>
              </div>
            )}

            {data.lokasiPekerjaan && (
              <div>
                <span className="text-slate-400 text-[10px] block uppercase font-semibold">Lokasi Pekerjaan</span>
                <span className="text-slate-200">{data.lokasiPekerjaan}</span>
              </div>
            )}

            {data.lokasiPit && (
              <div>
                <span className="text-slate-400 text-[10px] block uppercase font-semibold">Lokasi PIT</span>
                <span className="text-slate-200">{data.lokasiPit}</span>
              </div>
            )}
          </div>

          {/* SECTION: CHECKLIST ITEMS (RIGID / ARTIC) */}
          {(type === 'RIGID' || type === 'ARTIC') && data.items && data.items.length > 0 && (
            <div className="space-y-2">
              <div className="flex items-center justify-between">
                <span className="font-bold text-white uppercase tracking-wider text-xs">
                  Hasil 19 / 36 Parameter Checklist ({data.items.length} Item)
                </span>
                <div className="flex items-center space-x-2 text-[10px]">
                  <span className="px-2 py-0.5 rounded bg-emerald-500/15 text-emerald-300 font-bold">
                    {data.items.filter((i: any) => i.status === 'OK').length} OK
                  </span>
                  <span className="px-2 py-0.5 rounded bg-amber-500/15 text-amber-300 font-bold">
                    {data.items.filter((i: any) => i.status === 'MONITOR').length} Monitor
                  </span>
                  <span className="px-2 py-0.5 rounded bg-rose-500/15 text-rose-300 font-bold">
                    {data.items.filter((i: any) => i.status === 'DEFECT').length} Defect
                  </span>
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 max-h-64 overflow-y-auto p-1.5 bg-slate-950/60 rounded-xl border border-slate-800">
                {data.items.map((it: any, idx: number) => (
                  <div
                    key={idx}
                    className={`p-2 rounded-lg border flex items-center justify-between gap-2 ${
                      it.status === 'DEFECT'
                        ? 'bg-rose-950/20 border-rose-500/30'
                        : it.status === 'MONITOR'
                        ? 'bg-amber-950/20 border-amber-500/30'
                        : 'bg-slate-900 border-slate-800'
                    }`}
                  >
                    <div className="min-w-0 flex-1">
                      <span className="text-[11px] text-slate-200 block truncate">{it.name}</span>
                      {it.remark && <span className="text-[10px] text-amber-400 italic block">{it.remark}</span>}
                    </div>

                    <div className="shrink-0 flex items-center space-x-1">
                      {it.value && (
                        <span className="text-[10px] font-mono text-amber-400 bg-slate-850 px-1.5 py-0.5 rounded">
                          {it.value}
                        </span>
                      )}
                      <span
                        className={`text-[10px] font-bold px-2 py-0.5 rounded ${
                          it.status === 'OK'
                            ? 'bg-emerald-500/20 text-emerald-300'
                            : it.status === 'DEFECT'
                            ? 'bg-rose-500/20 text-rose-300'
                            : it.status === 'MONITOR'
                            ? 'bg-amber-500/20 text-amber-300'
                            : 'bg-slate-800 text-slate-400'
                        }`}
                      >
                        {it.status}
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* SECTION: BACKLOG MODULE SPECIFIC CONTENT */}
          {type === 'BACKLOG' && (
            <div className="space-y-3">
              <div className="bg-slate-850 p-3.5 rounded-xl border border-slate-800 space-y-2">
                <span className="text-[10px] text-slate-400 uppercase font-semibold block">Deskripsi Backlog</span>
                <p className="text-white text-xs leading-relaxed">{data.deskripsiBacklog}</p>
                <div className="grid grid-cols-2 sm:grid-cols-3 gap-2 pt-2 border-t border-slate-800 text-[11px]">
                  <div>
                    <span className="text-slate-400 block text-[10px]">MO Backlog:</span>
                    <strong className="text-amber-400 font-mono">{data.moBacklog || '-'}</strong>
                  </div>
                  <div>
                    <span className="text-slate-400 block text-[10px]">Nomor Reservasi:</span>
                    <strong className="text-white font-mono">{data.nomorReservasi || '-'}</strong>
                  </div>
                  <div>
                    <span className="text-slate-400 block text-[10px]">Sumber Temuan:</span>
                    <span className="text-slate-300">{data.sumberTemuan || 'MANUAL'}</span>
                  </div>
                </div>
              </div>

              {/* Spareparts list */}
              {data.parts && data.parts.length > 0 ? (
                <div className="space-y-1.5">
                  <span className="text-xs font-bold text-slate-300 flex items-center space-x-1.5">
                    <Package className="w-3.5 h-3.5 text-amber-400" />
                    <span>Daftar Sparepart Terkait ({data.parts.length} Item)</span>
                  </span>
                  <div className="space-y-1.5 max-h-48 overflow-y-auto">
                    {data.parts.map((p: any, pIdx: number) => (
                      <div
                        key={pIdx}
                        className="p-2.5 bg-slate-950 rounded-xl border border-slate-800 flex items-center justify-between text-xs"
                      >
                        <div>
                          <div className="flex items-center space-x-2">
                            <span className="font-mono font-bold text-amber-400">{p.partNumber}</span>
                            <span className="text-slate-300">{p.deskripsiPart}</span>
                          </div>
                        </div>
                        <span className="font-mono text-slate-200 bg-slate-800 px-2 py-0.5 rounded font-bold">
                          Qty: {p.qty} Pcs
                        </span>
                      </div>
                    ))}
                  </div>
                </div>
              ) : (
                data.partNumber && (
                  <div className="bg-slate-850 p-2.5 rounded-xl border border-slate-800 text-xs">
                    <span className="text-slate-400 text-[10px] block uppercase font-semibold">Sparepart Utama</span>
                    <span className="font-mono font-bold text-amber-400">{data.partNumber}</span> -{' '}
                    <span className="text-slate-200">{data.deskripsiPart}</span> (Qty: {data.qty})
                  </div>
                )
              )}
            </div>
          )}

          {/* SECTION: MIDLIFE MODULE SPECIFIC CONTENT */}
          {type === 'MIDLIFE' && (
            <div className="space-y-3">
              <div className="bg-slate-850 p-3.5 rounded-xl border border-sky-500/30 space-y-2.5">
                <span className="text-[10px] text-sky-400 uppercase font-bold block">Component / Activity</span>
                <p className="text-white text-xs leading-relaxed whitespace-pre-line">{data.componentActivity || '-'}</p>
                <div className="grid grid-cols-2 sm:grid-cols-3 gap-2 pt-2 border-t border-slate-800 text-[11px]">
                  <div>
                    <span className="text-slate-400 block text-[10px]">MO:</span>
                    <strong className="text-amber-400 font-mono">{data.mo || '-'}</strong>
                  </div>
                  <div>
                    <span className="text-slate-400 block text-[10px]">Reservasi:</span>
                    <strong className="text-sky-400 font-mono">{data.reservasi || '-'}</strong>
                  </div>
                  <div>
                    <span className="text-slate-400 block text-[10px]">Tanggal Eksekusi:</span>
                    <strong className="text-slate-200 font-mono">{data.tanggalEksekusi || '-'}</strong>
                  </div>
                </div>
                {data.catatanTambahan && (
                  <div className="pt-2 border-t border-slate-800">
                    <span className="text-slate-400 text-[10px] block uppercase font-semibold">Catatan Tambahan</span>
                    <p className="text-slate-300 text-xs">{data.catatanTambahan}</p>
                  </div>
                )}
              </div>
            </div>
          )}

          {/* SECTION: BAP MODULE SPECIFIC CONTENT */}
          {type === 'BAP' && (
            <div className="bg-slate-850 p-3.5 rounded-xl border border-slate-800 space-y-3">
              <div>
                <span className="text-[10px] text-rose-400 font-bold block uppercase mb-1">
                  Deskripsi Kerusakan & Gejala
                </span>
                <p className="text-white text-xs leading-relaxed whitespace-pre-line">{data.kerusakan}</p>
              </div>

              <div className="grid grid-cols-2 gap-3 pt-2 border-t border-slate-800">
                <div>
                  <span className="text-slate-400 text-[10px] block uppercase font-semibold">Estimasi Pekerjaan</span>
                  <span className="text-amber-400 font-semibold">{data.estimasiPekerjaan}</span>
                </div>
                <div>
                  <span className="text-slate-400 text-[10px] block uppercase font-semibold">Lokasi Pekerjaan</span>
                  <span className="text-slate-200">{data.lokasiPekerjaan}</span>
                </div>
              </div>

              {data.catatanTambahan && (
                <div className="pt-2 border-t border-slate-800">
                  <span className="text-slate-400 text-[10px] block uppercase font-semibold">Catatan Tambahan</span>
                  <p className="text-slate-300 text-xs">{data.catatanTambahan}</p>
                </div>
              )}
            </div>
          )}

          {/* SECTION: ACTIVITY MODULE SPECIFIC CONTENT */}
          {type === 'ACTIVITY' && (
            <div className="bg-slate-850 p-3.5 rounded-xl border border-slate-800 space-y-3">
              <div>
                <span className="text-[10px] text-emerald-400 font-bold block uppercase mb-1">
                  Deskripsi Aktivitas / Temuan
                </span>
                <p className="text-white text-xs leading-relaxed whitespace-pre-line">{data.deskripsiAktivitas}</p>
              </div>

              <div className="pt-2 border-t border-slate-800">
                <span className="text-[10px] text-amber-400 font-bold block uppercase mb-1">
                  Tindakan Perbaikan (Action)
                </span>
                <p className="text-slate-200 text-xs leading-relaxed whitespace-pre-line">{data.action}</p>
              </div>
            </div>
          )}

          {/* SECTION: MOL MODULE SPECIFIC CONTENT */}
          {type === 'MOL' && (
            <div className="space-y-3">
              <div className="bg-slate-850 p-3.5 rounded-xl border border-slate-800 space-y-1.5">
                <span className="text-[10px] text-amber-400 font-bold block uppercase">
                  MO DESCRIPTION
                </span>
                <p className="text-white text-xs leading-relaxed whitespace-pre-line">{data.moDescription || '-'}</p>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800 space-y-1.5">
                  <span className="text-[10px] text-sky-400 font-bold block uppercase">
                    ORIGINATOR ({data.originators?.length || 0})
                  </span>
                  <div className="space-y-1 font-mono text-xs text-slate-200">
                    {(data.originators || []).map((orig: string, idx: number) => (
                      <div key={idx}>
                        {idx + 1}. {orig}
                      </div>
                    ))}
                  </div>
                </div>

                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800 space-y-1.5">
                  <span className="text-[10px] text-emerald-400 font-bold block uppercase">
                    MECHANIC ({data.mechanics?.length || 0})
                  </span>
                  <div className="space-y-1 font-mono text-xs text-slate-200">
                    {(data.mechanics || []).map((mech: string, idx: number) => (
                      <div key={idx}>
                        {idx + 1}. {mech}
                      </div>
                    ))}
                  </div>
                </div>
              </div>

              <div className="bg-slate-850 p-3 rounded-xl border border-slate-800 space-y-2">
                <span className="text-[10px] text-amber-400 font-bold block uppercase">
                  PART LIST ({data.parts?.length || 0} Item)
                </span>
                <div className="space-y-1.5">
                  {(data.parts || []).map((p: any, pIdx: number) => (
                    <div
                      key={p.id || pIdx}
                      className="p-2 bg-slate-950 rounded-lg border border-slate-800 flex items-center justify-between text-xs font-mono"
                    >
                      <div className="min-w-0 pr-2">
                        <span className="text-amber-400 font-bold mr-2">{pIdx + 1}.</span>
                        <span className="text-white font-semibold">{p.partName || '-'}</span>
                        <span className="text-slate-400 ml-2">({p.partNumber || '-'})</span>
                      </div>
                      <span className="bg-slate-800 text-amber-300 px-2 py-0.5 rounded font-bold shrink-0">
                        Qty: {p.jumlah}
                      </span>
                    </div>
                  ))}
                </div>
              </div>

              <div className="bg-slate-850 p-3 rounded-xl border border-slate-800 flex items-center justify-between font-mono text-xs">
                <span className="text-slate-300 font-semibold">
                  {displayPhotos.length > 0
                    ? `Lampiran Foto MOL: ${displayPhotos.length} Foto`
                    : 'MECHANIC ORDER LIST'}
                </span>
                <span className="text-amber-400 font-bold">TERIMA KASIH</span>
              </div>
            </div>
          )}

          {/* SECTION: BUS REPORT SPECIFIC CONTENT */}
          {type === 'BUS' && (
            <div className="space-y-3">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5 font-mono">
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800">
                  <span className="text-[10px] text-amber-400 font-bold block uppercase">Major Component</span>
                  <span className="text-white font-semibold">
                    {formatBusCodePair(data.majorComponentCode, data.majorComponentDesc) || '-'}
                  </span>
                </div>
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800">
                  <span className="text-[10px] text-slate-400 font-bold block uppercase">Component Section</span>
                  <span className="text-white font-semibold">
                    {formatBusCodePair(data.componentSectionCode, data.componentSectionDesc) || '-'}
                  </span>
                </div>
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800">
                  <span className="text-[10px] text-slate-400 font-bold block uppercase">Sub Comp / Parts Group</span>
                  <span className="text-white font-semibold">
                    {formatBusCodePair(data.subCompCode, data.subCompDesc) || '-'}
                  </span>
                </div>
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800">
                  <span className="text-[10px] text-amber-400 font-bold block uppercase">Symptom Code &amp; Description</span>
                  <span className="text-white font-semibold">
                    {formatBusCodePair(data.symptomCode, data.symptomDesc) || '-'}
                  </span>
                </div>
              </div>

              {/* Problem Description, Analysis Why 1-3 & Action Repair */}
              <div className="bg-slate-850 p-3.5 rounded-xl border border-slate-800 space-y-2.5 font-mono text-xs">
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                  <div>
                    <span className="text-[10px] text-slate-400 font-bold block uppercase">
                      Received Problem Description
                    </span>
                    <span className="text-white">{data.receivedProblemDescription || '-'}</span>
                  </div>
                  <div>
                    <span className="text-[10px] text-slate-400 font-bold block uppercase">
                      Actual Problem Description
                    </span>
                    <span className="text-white">{data.actualProblemDescription || '-'}</span>
                  </div>
                  <div>
                    <span className="text-[10px] text-slate-400 font-bold block uppercase">Operator Note</span>
                    <span className="text-slate-200">{data.operatorNote || '-'}</span>
                  </div>
                  <div>
                    <span className="text-[10px] text-slate-400 font-bold block uppercase">Problem Berulang</span>
                    <span
                      className={`font-bold ${
                        data.problemBerulang === 'YA' ? 'text-rose-400' : 'text-emerald-400'
                      }`}
                    >
                      {data.problemBerulang === 'YA' ? 'Ya' : 'Tidak'}
                    </span>
                  </div>
                </div>

                <div className="pt-2 border-t border-slate-800 grid grid-cols-1 sm:grid-cols-3 gap-2">
                  <div>
                    <span className="text-[10px] text-sky-400 font-bold block uppercase">Why 1</span>
                    <span className="text-slate-200">{data.why1 || '-'}</span>
                  </div>
                  <div>
                    <span className="text-[10px] text-sky-400 font-bold block uppercase">Why 2</span>
                    <span className="text-slate-200">{data.why2 || '-'}</span>
                  </div>
                  <div>
                    <span className="text-[10px] text-sky-400 font-bold block uppercase">Why 3</span>
                    <span className="text-slate-200">{data.why3 || '-'}</span>
                  </div>
                </div>

                <div className="pt-2 border-t border-slate-800 grid grid-cols-1 sm:grid-cols-3 gap-2.5">
                  <div className="sm:col-span-2">
                    <span className="text-[10px] text-emerald-400 font-bold block uppercase">Action Repair</span>
                    <span className="text-white">{data.actionRepair || '-'}</span>
                  </div>
                  <div>
                    <span className="text-[10px] text-amber-400 font-bold block uppercase">
                      Part Number Causing Failure
                    </span>
                    <span className="text-amber-300 font-bold">{data.partNumberCausingFailure || '-'}</span>
                  </div>
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5 font-mono">
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800">
                  <span className="text-[10px] text-rose-400 font-bold block uppercase">Failure Code</span>
                  <span className="text-white font-semibold">
                    {formatBusCodePair(data.failureCode, data.failureDesc) || '-'}
                  </span>
                </div>
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800">
                  <span className="text-[10px] text-sky-400 font-bold block uppercase">Diagnosis Code</span>
                  <span className="text-white font-semibold">
                    {formatBusCodePair(data.diagnosisCode, data.diagnosisDesc) || '-'}
                  </span>
                </div>
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800">
                  <span className="text-[10px] text-sky-300 font-bold block uppercase">Reason Code</span>
                  <span className="text-white font-semibold">
                    {formatBusCodePair(data.reasonCode, data.reasonDesc) || '-'}
                  </span>
                </div>
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800">
                  <span className="text-[10px] text-slate-400 font-bold block uppercase">Finding Code</span>
                  <span className="text-white font-semibold">
                    {formatBusCodePair(data.findingCode, data.findingDesc) || '-'}
                  </span>
                </div>
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800">
                  <span className="text-[10px] text-slate-400 font-bold block uppercase">Area Code</span>
                  <span className="text-white font-semibold">
                    {formatBusCodePair(data.areaCode, data.areaDesc) || '-'}
                  </span>
                </div>
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800">
                  <span className="text-[10px] text-emerald-400 font-bold block uppercase">Action Code</span>
                  <span className="text-emerald-300 font-bold">
                    {formatBusCodePair(data.actionCode, data.actionDesc) || '-'}
                  </span>
                </div>
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800">
                  <span className="text-[10px] text-sky-400 font-bold block uppercase">RFU Date</span>
                  <span className="text-white font-semibold">{data.rfuDate || '-'}</span>
                </div>
                <div className="bg-slate-850 p-3 rounded-xl border border-slate-800">
                  <span className="text-[10px] text-sky-400 font-bold block uppercase">RFU Time</span>
                  <span className="text-white font-semibold">{data.rfuTime || '-'}</span>
                </div>
              </div>

              {(data.specialInstructionCode || data.catatanTambahan) && (
                <div className="bg-slate-850 p-3.5 rounded-xl border border-slate-800 space-y-2">
                  {data.specialInstructionCode && (
                    <div>
                      <span className="text-[10px] text-amber-400 font-bold block uppercase">
                        Special Instruction
                      </span>
                      <span className="text-white font-mono font-bold">
                        {formatBusCodePair(data.specialInstructionCode, data.specialInstructionDesc || '')}
                      </span>
                    </div>
                  )}
                  {data.catatanTambahan && (
                    <div>
                      <span className="text-[10px] text-slate-400 font-bold block uppercase">
                        Catatan Tambahan
                      </span>
                      <p className="text-slate-200 text-xs">{data.catatanTambahan}</p>
                    </div>
                  )}
                </div>
              )}
            </div>
          )}

          {/* SECTION: LINKED BACKLOGS FOR RIGID, ARTIC, OR UNIT (BISA DILIHAT DAN DIUBAH) */}
          {(type === 'RIGID' || type === 'ARTIC' || type === 'UNIT') && (
            <div className="bg-slate-850/90 border border-amber-500/30 rounded-xl p-3.5 space-y-2.5">
              <div className="flex items-center justify-between">
                <div className="flex items-center space-x-2">
                  <AlertOctagon className="w-4 h-4 text-amber-400" />
                  <span className="font-bold text-white text-xs">
                    Backlog Terkait Unit ({linkedBacklogs.length} Item)
                  </span>
                </div>
                <span className="text-[10px] text-amber-400 font-semibold bg-amber-500/10 px-2 py-0.5 rounded-full border border-amber-500/20 font-mono">
                  Dapat Dilihat & Diubah
                </span>
              </div>

              {linkedBacklogs.length > 0 ? (
                <div className="space-y-1.5 max-h-48 overflow-y-auto pr-1">
                  {linkedBacklogs.map((b, bIdx) => (
                    <div
                      key={`detail-bl-${b.id}-${bIdx}`}
                      className="p-2.5 bg-slate-900 border border-slate-800 rounded-xl flex items-center justify-between gap-2"
                    >
                      <div className="min-w-0 flex-1">
                        <div className="flex items-center space-x-2">
                          <span className="font-bold font-mono text-amber-400">{b.partNumber || b.moBacklog}</span>
                          <span
                            className={`text-[9px] px-1.5 py-0.2 rounded font-mono font-bold ${
                              b.status === 'READY_TO_INSTALL'
                                ? 'bg-blue-500/20 text-blue-300'
                                : b.status === 'CLOSED'
                                ? 'bg-emerald-500/20 text-emerald-300'
                                : 'bg-amber-500/20 text-amber-300'
                            }`}
                          >
                            {b.status}
                          </span>
                        </div>
                        <p className="text-slate-300 text-xs truncate mt-0.5">{b.deskripsiBacklog}</p>
                      </div>

                      <div className="flex items-center space-x-1 shrink-0">
                        {onViewBacklog && (
                          <button
                            type="button"
                            onClick={() => onViewBacklog(b)}
                            className="p-1.5 bg-blue-500/15 hover:bg-blue-500/25 text-blue-300 border border-blue-500/30 rounded-lg text-xs font-semibold flex items-center space-x-1 transition"
                            title="Lihat Detail Backlog"
                          >
                            <Eye className="w-3.5 h-3.5" />
                            <span className="hidden sm:inline">Lihat</span>
                          </button>
                        )}
                        {handleEditBacklog && (
                          <button
                            type="button"
                            onClick={() => handleEditBacklog(b)}
                            className="p-1.5 bg-amber-500/20 hover:bg-amber-500/30 text-amber-300 border border-amber-500/40 rounded-lg text-xs font-bold flex items-center space-x-1 transition"
                            title="Ubah Backlog Ini"
                          >
                            <Edit3 className="w-3.5 h-3.5" />
                            <span>Ubah</span>
                          </button>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-[11px] text-slate-500 italic py-1">
                  Tidak ada catatan backlog tertunda untuk unit ini.
                </p>
              )}
            </div>
          )}

          {/* SECTION: LINKED MIDLIFE FOR RIGID, ARTIC, OR UNIT */}
          {(type === 'RIGID' || type === 'ARTIC' || type === 'UNIT') && (
            <div className="bg-slate-850/90 border border-sky-500/30 rounded-xl p-3.5 space-y-2.5">
              <div className="flex items-center justify-between">
                <div className="flex items-center space-x-2">
                  <CalendarClock className="w-4 h-4 text-sky-400" />
                  <span className="font-bold text-white text-xs">
                    Midlife Terkait Unit ({linkedMidlife.length} Item)
                  </span>
                </div>
                <span className="text-[10px] text-sky-400 font-semibold bg-sky-500/10 px-2 py-0.5 rounded-full border border-sky-500/20 font-mono">
                  Dapat Dilihat &amp; Diubah
                </span>
              </div>

              {linkedMidlife.length > 0 ? (
                <div className="space-y-1.5 max-h-48 overflow-y-auto pr-1">
                  {linkedMidlife.map((m, mIdx) => (
                    <div
                      key={`detail-ml-${m.id}-${mIdx}`}
                      className="p-2.5 bg-slate-900 border border-slate-800 rounded-xl flex items-center justify-between gap-2"
                    >
                      <div className="min-w-0 flex-1">
                        <div className="flex items-center flex-wrap gap-1.5">
                          <span className="font-bold font-mono text-sky-400">{m.mo || m.reservasi || m.id}</span>
                          {m.reservasi && (
                            <span className="text-[10px] font-mono text-slate-400">Res: {m.reservasi}</span>
                          )}
                          <span
                            className={`text-[9px] px-1.5 py-0.2 rounded font-mono font-bold ${
                              m.status === 'CLOSED'
                                ? 'bg-emerald-500/20 text-emerald-300'
                                : m.status === 'SCHEDULED' || m.status === 'IN_PROGRESS'
                                ? 'bg-sky-500/20 text-sky-300'
                                : 'bg-amber-500/20 text-amber-300'
                            }`}
                          >
                            {m.status}
                          </span>
                          <span className="text-[10px] font-mono text-slate-400">{m.tanggalEksekusi}</span>
                        </div>
                        <p className="text-slate-300 text-xs truncate mt-0.5">{m.componentActivity}</p>
                      </div>

                      <div className="flex items-center space-x-1 shrink-0">
                        {onViewMidlife && (
                          <button
                            type="button"
                            onClick={() => onViewMidlife(m)}
                            className="p-1.5 bg-blue-500/15 hover:bg-blue-500/25 text-blue-300 border border-blue-500/30 rounded-lg text-xs font-semibold flex items-center space-x-1 transition"
                            title="Lihat Detail Midlife"
                          >
                            <Eye className="w-3.5 h-3.5" />
                            <span className="hidden sm:inline">Lihat</span>
                          </button>
                        )}
                        {handleEditMidlife && (
                          <button
                            type="button"
                            onClick={() => handleEditMidlife(m)}
                            className="p-1.5 bg-sky-500/20 hover:bg-sky-500/30 text-sky-300 border border-sky-500/40 rounded-lg text-xs font-bold flex items-center space-x-1 transition"
                            title="Ubah Midlife Ini"
                          >
                            <Edit3 className="w-3.5 h-3.5" />
                            <span>Ubah</span>
                          </button>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-[11px] text-slate-500 italic py-1">
                  Tidak ada catatan midlife terdaftar untuk unit ini.
                </p>
              )}
            </div>
          )}

          {/* Photos Gallery */}
          {displayPhotos.length > 0 && (
            <div className="space-y-2 pt-1 border-t border-slate-800">
              <span className="text-xs font-semibold text-slate-300 flex items-center space-x-1.5">
                <Camera className="w-3.5 h-3.5 text-amber-400" />
                <span>
                  {type === 'RIGID' || type === 'ARTIC'
                    ? `Dokumentasi Foto Backlog, Midlife & Add Activity (${displayPhotos.length} Foto)`
                    : `Dokumentasi Foto (${displayPhotos.length} Foto)`}{' '}
                  - Klik untuk memperbesar
                </span>
              </span>
              <div className="flex flex-wrap gap-2">
                {displayPhotos.map((pUrl: string, pIdx: number) => (
                  <button
                    key={pIdx}
                    type="button"
                    onClick={() => {
                      if (onOpenPhotoPreview) {
                        onOpenPhotoPreview(displayPhotos, pIdx);
                      } else {
                        setPreviewPhoto({ urls: displayPhotos, index: pIdx });
                      }
                    }}
                    className="relative group w-20 h-20 sm:w-24 sm:h-24 rounded-xl overflow-hidden border border-slate-700 bg-slate-950 hover:border-amber-400 transition"
                  >
                    <img
                      src={pUrl}
                      alt={`Foto ${pIdx + 1}`}
                      className="w-full h-full object-cover group-hover:scale-105 transition duration-200"
                    />
                    <span className="absolute bottom-0 right-0 bg-slate-950/80 text-amber-400 text-[9px] font-bold px-1.5 py-0.5 rounded-tl">
                      #{pIdx + 1}
                    </span>
                  </button>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Footer Actions */}
        <div className="px-5 py-3.5 border-t border-[rgba(242,239,235,0.1)] bg-[#18181b] flex items-center justify-between shrink-0 font-mono text-xs">
          <button
            type="button"
            onClick={onClose}
            className="px-4 py-2 bg-[#111113] hover:bg-[rgba(242,239,235,0.08)] text-[rgba(242,239,235,0.7)] border border-[rgba(242,239,235,0.15)] rounded uppercase font-bold transition"
          >
            Tutup
          </button>

          <div className="flex items-center space-x-2">
            {type !== 'UNIT' && (
              <>
                <button
                  type="button"
                  onClick={() => {
                    const message =
                      type === 'RIGID'
                        ? formatDailyRigidWhatsApp(data, linkedBacklogs, linkedActivities, linkedMidlife)
                        : type === 'ARTIC'
                        ? formatDailyArticWhatsApp(data, linkedBacklogs, linkedActivities, linkedMidlife)
                        : type === 'BAP'
                        ? formatBAPWhatsApp(data)
                        : type === 'BACKLOG'
                        ? formatBacklogWhatsApp(data)
                        : type === 'MIDLIFE'
                        ? formatMidlifeWhatsApp(data)
                        : type === 'MOL'
                        ? formatMolWhatsApp(data)
                        : type === 'BUS'
                        ? formatBusWhatsApp(data)
                        : formatActivityWhatsApp(data);
                    shareToWhatsApp(message, {
                      photoUrls: displayPhotos,
                      title,
                    });
                  }}
                  className="py-2 px-3.5 bg-[#4ade80] hover:bg-[#22c55e] text-[#111113] font-black rounded uppercase tracking-wider flex items-center space-x-1.5 transition shadow-md shadow-[#4ade80]/20 active:scale-95"
                >
                  <MessageSquare className="w-3.5 h-3.5" />
                  <span>Share WA</span>
                </button>
                <button
                  type="button"
                  onClick={() => {
                    const message =
                      type === 'RIGID'
                        ? formatDailyRigidWhatsApp(data, linkedBacklogs, linkedActivities, linkedMidlife)
                        : type === 'ARTIC'
                        ? formatDailyArticWhatsApp(data, linkedBacklogs, linkedActivities, linkedMidlife)
                        : type === 'BAP'
                        ? formatBAPWhatsApp(data)
                        : type === 'BACKLOG'
                        ? formatBacklogWhatsApp(data)
                        : type === 'MIDLIFE'
                        ? formatMidlifeWhatsApp(data)
                        : type === 'MOL'
                        ? formatMolWhatsApp(data)
                        : type === 'BUS'
                        ? formatBusWhatsApp(data)
                        : formatActivityWhatsApp(data);
                    setGroupShareData({
                      title,
                      message,
                      photoUrls: displayPhotos,
                    });
                  }}
                  className="py-2 px-3.5 bg-emerald-600 hover:bg-emerald-500 text-white font-black rounded uppercase tracking-wider flex items-center space-x-1.5 transition shadow-md shadow-emerald-600/20 active:scale-95"
                  title="Share Langsung ke Group WhatsApp"
                >
                  <Users className="w-3.5 h-3.5" />
                  <span>Group WA</span>
                </button>
              </>
            )}
            {onEdit && (
              <button
                type="button"
                onClick={() => {
                  onClose();
                  onEdit();
                }}
                className="py-2 px-4 bg-[#facc15] hover:bg-[#fde047] text-[#111113] font-black rounded uppercase tracking-wider flex items-center space-x-1.5 transition shadow-md shadow-[#facc15]/20 active:scale-95"
              >
                <Edit3 className="w-3.5 h-3.5" />
                <span>Ubah Data</span>
              </button>
            )}
            {onPrint && (
              <button
                type="button"
                onClick={() => {
                  onClose();
                  onPrint();
                }}
                className="py-2 px-4 bg-[#111113] hover:bg-[rgba(242,239,235,0.08)] text-[#f2efeb] border border-[rgba(242,239,235,0.15)] rounded uppercase font-bold flex items-center space-x-1.5 transition"
              >
                <Printer className="w-3.5 h-3.5 text-[#facc15]" />
                <span>PDF &amp; Print</span>
              </button>
            )}
          </div>
        </div>
      </div>

      {previewPhoto && (
        <PhotoPreviewModal
          isOpen={true}
          onClose={() => setPreviewPhoto(null)}
          photoUrl={previewPhoto.urls[previewPhoto.index]}
          photoUrls={previewPhoto.urls}
          initialIndex={previewPhoto.index}
          title={`Foto Dokumentasi: ${title}`}
          subtitle={`Foto ${previewPhoto.index + 1} dari ${previewPhoto.urls.length}`}
        />
      )}

      <WhatsAppGroupShareModal
        isOpen={!!groupShareData}
        onClose={() => setGroupShareData(null)}
        title={groupShareData?.title || title}
        messageText={groupShareData?.message || ''}
        photoUrls={groupShareData?.photoUrls || []}
      />
    </div>
  );
};
