import React from 'react';
import {
  BatteryCharging,
  Bell,
  Bluetooth,
  ClipboardList,
  Clock,
  CreditCard,
  Disc3,
  Dumbbell,
  ExternalLink,
  Gauge,
  Instagram,
  KeyRound,
  Layers,
  Lock,
  MessageCircle,
  Music2,
  Navigation,
  Package,
  Phone,
  PlaySquare,
  RotateCcw,
  ShieldCheck,
  Sliders,
  Sparkles,
  Sun,
  Timer,
  Trophy,
  VolumeX,
} from 'lucide-react';
import {IslandActivity, IslandCalibration} from '../types/island';

interface IslandControlsPanelProps {
  activity: IslandActivity;
  secondaryActivity: IslandActivity | null;
  expanded: boolean;
  onSelectActivity: (a: IslandActivity) => void;
  onToggleSecondary: () => void;
  onToggleExpand: () => void;
  onCycleSystemAlert: () => void;
  calibration: IslandCalibration;
  onChangeCalibration: (next: IslandCalibration) => void;
  onResetCalibration: () => void;
}

const LIVE_ACTIVITIES: {
  id: IslandActivity;
  label: string;
  icon: React.FC<{className?: string}>;
}[] = [
  {id: 'ai', label: 'IA (Siri)', icon: Sparkles},
  {id: 'weather', label: 'Clima 23°', icon: Sun},
  {id: 'gaming', label: 'Gaming HUD', icon: Gauge},
  {id: 'maps', label: 'Google Maps', icon: Navigation},
  {id: 'waze', label: 'Waze GPS', icon: Navigation},
  {id: 'music', label: 'Spotify', icon: Disc3},
  {id: 'youtube', label: 'YouTube', icon: PlaySquare},
  {id: 'tiktok', label: 'TikTok', icon: Music2},
  {id: 'call', label: 'Llamada WA', icon: Phone},
  {id: 'amazon', label: 'Amazon ETA', icon: Package},
  {id: 'mercadolibre', label: 'Mercado Libre', icon: Package},
  {id: 'workout', label: 'Ejercicio', icon: Dumbbell},
  {id: 'timer', label: 'Temporizador', icon: Clock},
  {id: 'sports', label: 'Deportes', icon: Trophy},
  {id: 'whatsapp', label: 'WhatsApp', icon: MessageCircle},
  {id: 'telegram', label: 'Telegram', icon: MessageCircle},
  {id: 'app_launch', label: 'App Launch', icon: ExternalLink},
  {id: 'pomodoro', label: 'Focus 25m', icon: Timer},
];

const SYSTEM_ALERTS: {
  id: IslandActivity;
  label: string;
  icon: React.FC<{className?: string}>;
}[] = [
  {id: 'payment', label: 'Pago NFC', icon: CreditCard},
  {id: 'connectivity', label: 'Audífonos BT', icon: Bluetooth},
  {id: 'charging', label: 'Carga 67W', icon: BatteryCharging},
  {id: 'clipboard', label: 'Stash', icon: ClipboardList},
  {id: 'telemetry', label: 'Telemetría', icon: Gauge},
  {id: 'password', label: 'Clave offline', icon: KeyRound},
  {id: 'system', label: 'Estado tel.', icon: VolumeX},
  {id: 'idle', label: 'Barra hora', icon: Layers},
];

export const IslandControlsPanel: React.FC<IslandControlsPanelProps> = ({
  activity,
  secondaryActivity,
  expanded,
  onSelectActivity,
  onToggleSecondary,
  onToggleExpand,
  onCycleSystemAlert,
  calibration,
  onChangeCalibration,
  onResetCalibration,
}) => {
  return (
    <div className="flex flex-col gap-5">
      <div className="bg-[#141417] border border-[#26262B] rounded-2xl p-5 flex flex-col gap-4">
        <div className="flex items-center justify-between border-b border-[#26262B] pb-3">
          <h3 className="text-base font-semibold text-[#F4F4F5]">
            Actividades en vivo y GPS
          </h3>
          <button
            type="button"
            onClick={onToggleExpand}
            className="px-3 py-1.5 rounded-lg bg-[#0B0B0D] border border-[#26262B] hover:border-[#D71921] text-xs font-medium text-[#F4F4F5] transition-colors"
          >
            {expanded ? 'Contraer Notch' : 'Expandir Notch'}
          </button>
        </div>

        <div className="grid grid-cols-3 gap-2">
          {LIVE_ACTIVITIES.map((item) => {
            const active = activity === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => onSelectActivity(item.id)}
                className={`px-2.5 py-2.5 rounded-xl border text-xs font-medium flex items-center gap-1.5 transition-colors min-h-[40px] ${
                  active
                    ? 'bg-[#D71921] border-[#D71921] text-white'
                    : 'bg-[#0B0B0D] border-[#26262B] text-[#D4D4D8] hover:border-[#3A3A44]'
                }`}
              >
                <item.icon className="w-3.5 h-3.5 shrink-0" />
                <span className="truncate">{item.label}</span>
              </button>
            );
          })}
        </div>

        <div className="pt-2 border-t border-[#26262B] flex flex-col gap-2">
          <div className="flex items-center justify-between">
            <span className="text-xs font-medium text-[#9CA3AF]">
              Alertas y estado del sistema
            </span>
            {activity === 'system' && (
              <button
                type="button"
                onClick={onCycleSystemAlert}
                className="text-[11px] font-medium text-[#D71921] hover:underline"
              >
                Cambiar estado
              </button>
            )}
          </div>
          <div className="grid grid-cols-3 gap-2">
            {SYSTEM_ALERTS.map((item) => {
              const active = activity === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => onSelectActivity(item.id)}
                  className={`px-2.5 py-2 rounded-xl border text-xs font-medium flex items-center gap-1.5 transition-colors min-h-[38px] ${
                    active
                      ? 'bg-[#D71921] border-[#D71921] text-white'
                      : 'bg-[#0B0B0D] border-[#26262B] text-[#D4D4D8] hover:border-[#3A3A44]'
                  }`}
                >
                  <item.icon className="w-3.5 h-3.5 shrink-0" />
                  <span className="truncate">{item.label}</span>
                </button>
              );
            })}
          </div>
        </div>

        <div className="flex items-center justify-between pt-2 border-t border-[#26262B]">
          <div>
            <div className="text-xs font-medium text-[#F4F4F5]">
              Multitarea dividida (2 actividades)
            </div>
            <div className="text-[11px] text-[#9CA3AF]">
              Toca la burbuja circular lateral para intercambiarlas
            </div>
          </div>
          <button
            type="button"
            onClick={onToggleSecondary}
            className={`px-3 py-1.5 rounded-lg border text-xs font-medium transition-colors min-h-[34px] ${
              secondaryActivity !== null
                ? 'bg-[#D71921] border-[#D71921] text-white'
                : 'bg-[#0B0B0D] border-[#26262B] text-[#9CA3AF]'
            }`}
          >
            {secondaryActivity !== null ? 'Activo' : 'Activar'}
          </button>
        </div>
      </div>

      <div className="bg-[#141417] border border-[#26262B] rounded-2xl p-5 flex flex-col gap-4">
        <div className="flex items-center justify-between border-b border-[#26262B] pb-3">
          <div className="flex items-center gap-2">
            <Sliders className="w-4 h-4 text-[#D71921]" />
            <h3 className="text-base font-semibold text-[#F4F4F5]">
              Personalizar Notch y Privacidad
            </h3>
          </div>
          <button
            type="button"
            onClick={onResetCalibration}
            className="inline-flex items-center gap-1 text-xs text-[#9CA3AF] hover:text-[#F4F4F5] transition-colors"
          >
            <RotateCcw className="w-3 h-3" />
            Restablecer
          </button>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div className="flex flex-col gap-1.5">
            <div className="flex items-center justify-between text-xs">
              <span className="text-[#9CA3AF]">Posición vertical</span>
              <span className="font-mono text-[#F4F4F5] tabular-nums">{calibration.verticalOffset} px</span>
            </div>
            <input type="range" min={-8} max={10} value={calibration.verticalOffset} onChange={(e) => onChangeCalibration({...calibration, verticalOffset: Number(e.target.value)})} className="w-full accent-[#D71921] cursor-pointer" />
          </div>
          <div className="flex flex-col gap-1.5">
            <div className="flex items-center justify-between text-xs">
              <span className="text-[#9CA3AF]">Posición horizontal</span>
              <span className="font-mono text-[#F4F4F5] tabular-nums">{calibration.horizontalOffset} px</span>
            </div>
            <input type="range" min={-16} max={16} value={calibration.horizontalOffset} onChange={(e) => onChangeCalibration({...calibration, horizontalOffset: Number(e.target.value)})} className="w-full accent-[#D71921] cursor-pointer" />
          </div>
          <div className="flex flex-col gap-1.5">
            <div className="flex items-center justify-between text-xs">
              <span className="text-[#9CA3AF]">Ancho activo</span>
              <span className="font-mono text-[#F4F4F5] tabular-nums">{calibration.maxCompactWidth} px</span>
            </div>
            <input type="range" min={116} max={156} value={calibration.maxCompactWidth} onChange={(e) => onChangeCalibration({...calibration, maxCompactWidth: Number(e.target.value)})} className="w-full accent-[#D71921] cursor-pointer" />
          </div>
          <div className="flex flex-col gap-1.5">
            <div className="flex items-center justify-between text-xs">
              <span className="text-[#9CA3AF]">Espacio cámara</span>
              <span className="font-mono text-[#F4F4F5] tabular-nums">{calibration.cameraGap} px</span>
            </div>
            <input type="range" min={18} max={42} value={calibration.cameraGap} onChange={(e) => onChangeCalibration({...calibration, cameraGap: Number(e.target.value)})} className="w-full accent-[#D71921] cursor-pointer" />
          </div>
        </div>

        <div className="flex flex-col gap-2 pt-2 border-t border-[#26262B]">
          {(
            [
              {key: 'touchSafeMode', label: 'Modo 100% táctil (debajo de barra)', onLabel: 'Activo', offLabel: 'Cámara'},
              {key: 'monochromeFocus', label: 'Modo Monochrome Focus (1-bit)', onLabel: 'Mono', offLabel: 'Color'},
              {key: 'cleanStatusBarPreview', label: 'Vista previa sin Wi-Fi ni hora', onLabel: 'Limpio', offLabel: 'Normal'},
              {key: 'showCoverArt', label: 'Mostrar portadas (Spotify / YouTube)', onLabel: 'Activo', offLabel: 'Icono'},
              {key: 'bouncyAnimation', label: 'Animación mecánica Nothing OS', onLabel: 'Nítida', offLabel: 'Directa'},
              {key: 'enableGestures', label: 'Gestos (toque / mantener / deslizar)', onLabel: 'Activo', offLabel: 'Simple'},
              {key: 'privacyCam', label: 'Simular alerta roja (Cámara)', onLabel: 'Cámara', offLabel: 'Apagado'},
              {key: 'privacyMic', label: 'Simular alerta roja (Micrófono)', onLabel: 'Mic', offLabel: 'Apagado'},
            ] as const
          ).map((toggle) => (
            <div key={toggle.key} className="flex items-center justify-between gap-2">
              <span className="text-xs text-[#D4D4D8]">{toggle.label}</span>
              <button
                type="button"
                onClick={() => onChangeCalibration({...calibration, [toggle.key]: !calibration[toggle.key]})}
                className={`px-3 py-1 rounded-lg border text-xs font-medium transition-colors min-h-[30px] ${
                  calibration[toggle.key]
                    ? toggle.key === 'privacyCam'
                      ? 'bg-[#16A34A] border-[#16A34A] text-white'
                      : toggle.key === 'privacyMic'
                        ? 'bg-[#EA580C] border-[#EA580C] text-white'
                        : 'bg-[#D71921] border-[#D71921] text-white'
                    : 'bg-[#0B0B0D] border-[#26262B] text-[#9CA3AF]'
                }`}
              >
                {calibration[toggle.key] ? toggle.onLabel : toggle.offLabel}
              </button>
            </div>
          ))}

          <div className="flex items-center justify-between pt-1">
            <div className="flex items-center gap-2">
              <Lock className="w-3.5 h-3.5 text-[#9CA3AF]" />
              <span className="text-xs text-[#D4D4D8]">Ocultar mensajes en bloqueo</span>
            </div>
            <button
              type="button"
              onClick={() => onChangeCalibration({...calibration, hideOnLockScreen: !calibration.hideOnLockScreen})}
              className={`px-3 py-1 rounded-lg border text-xs font-medium transition-colors min-h-[30px] ${
                calibration.hideOnLockScreen ? 'bg-[#D71921] border-[#D71921] text-white' : 'bg-[#0B0B0D] border-[#26262B] text-[#9CA3AF]'
              }`}
            >
              {calibration.hideOnLockScreen ? 'Protegido' : 'Visible'}
            </button>
          </div>
        </div>

        <div className="pt-2 border-t border-[#26262B] flex items-start gap-2.5 text-xs text-[#9CA3AF]">
          <ShieldCheck className="w-4 h-4 text-[#16A34A] shrink-0 mt-0.5" />
          <p className="leading-relaxed">
            La app Android v1.6.0 incluye portadas reales en YouTube, iconos reales al abrir apps (Facebook, WhatsApp, etc.), efecto gota estilo iPhone al cerrar apps, expansión al encender y contracción al apagar pantalla, auto-ocultado en videos/películas (vertical u horizontal), tarjeta limpia de reloj y Gestor de IA.
          </p>
        </div>
      </div>
    </div>
  );
};
