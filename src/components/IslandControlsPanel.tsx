import React from 'react';
import {
  BatteryCharging,
  Bell,
  Clock,
  Disc3,
  Instagram,
  Layers,
  Lock,
  MessageCircle,
  Phone,
  ShieldCheck,
  Sliders,
} from 'lucide-react';
import {IslandActivity, IslandCalibration} from '../types/island';

interface IslandControlsPanelProps {
  activity: IslandActivity;
  secondaryActivity: IslandActivity | null;
  expanded: boolean;
  onSelectActivity: (a: IslandActivity) => void;
  onToggleSecondary: () => void;
  onToggleExpand: () => void;
  calibration: IslandCalibration;
  onChangeCalibration: (next: IslandCalibration) => void;
}

const ACTIVITIES: {
  id: IslandActivity;
  label: string;
  icon: React.FC<{className?: string}>;
}[] = [
  {id: 'whatsapp', label: 'WhatsApp', icon: MessageCircle},
  {id: 'instagram', label: 'Instagram', icon: Instagram},
  {id: 'call', label: 'Llamada', icon: Phone},
  {id: 'music', label: 'Spotify', icon: Disc3},
  {id: 'timer', label: 'Temporizador', icon: Clock},
  {id: 'charging', label: 'Carga rápida', icon: BatteryCharging},
  {id: 'other_app', label: 'Otras apps', icon: Bell},
  {id: 'idle', label: 'Reposo', icon: Layers},
];

export const IslandControlsPanel: React.FC<IslandControlsPanelProps> = ({
  activity,
  secondaryActivity,
  expanded,
  onSelectActivity,
  onToggleSecondary,
  onToggleExpand,
  calibration,
  onChangeCalibration,
}) => {
  return (
    <div className="flex flex-col gap-5">
      <div className="bg-[#141417] border border-[#26262B] rounded-2xl p-5 flex flex-col gap-4">
        <div className="flex items-center justify-between border-b border-[#26262B] pb-3">
          <h3 className="text-base font-semibold text-[#F4F4F5]">
            Probar Apps y Llamadas
          </h3>
          <button
            type="button"
            onClick={onToggleExpand}
            className="px-3 py-1.5 rounded-lg bg-[#0B0B0D] border border-[#26262B] hover:border-[#D71921] text-xs font-medium text-[#F4F4F5] transition-colors"
          >
            {expanded ? 'Contraer Notch' : 'Expandir Notch'}
          </button>
        </div>

        <div className="grid grid-cols-2 gap-2">
          {ACTIVITIES.map((item) => {
            const active = activity === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => onSelectActivity(item.id)}
                className={`px-3 py-2.5 rounded-xl border text-xs font-medium flex items-center gap-2 transition-colors min-h-[40px] ${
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

        <div className="flex items-center justify-between pt-2 border-t border-[#26262B]">
          <div>
            <div className="text-xs font-medium text-[#F4F4F5]">
              Doble actividad en barra superior
            </div>
            <div className="text-[11px] text-[#9CA3AF]">
              Burbuja compacta junto al notch sin tocar la batería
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
              Ajuste Seguro Nothing Phone (3)
            </h3>
          </div>
          <span className="font-mono text-xs text-[#9CA3AF]">Sin Glyph</span>
        </div>

        <div className="flex flex-col gap-1.5">
          <div className="flex items-center justify-between text-xs">
            <span className="text-[#9CA3AF]">Ancho en reposo</span>
            <span className="font-mono text-[#F4F4F5] tabular-nums">
              {calibration.idleWidth} px
            </span>
          </div>
          <input
            type="range"
            min={64}
            max={112}
            value={calibration.idleWidth}
            onChange={(e) =>
              onChangeCalibration({
                ...calibration,
                idleWidth: Number(e.target.value),
              })
            }
            aria-label="Ancho en reposo"
            className="w-full accent-[#D71921] cursor-pointer"
          />
        </div>

        <div className="flex flex-col gap-1.5">
          <div className="flex items-center justify-between text-xs">
            <span className="text-[#9CA3AF]">Ancho máximo con notificación</span>
            <span className="font-mono text-[#F4F4F5] tabular-nums">
              {calibration.maxCompactWidth} px
            </span>
          </div>
          <input
            type="range"
            min={116}
            max={152}
            value={calibration.maxCompactWidth}
            onChange={(e) =>
              onChangeCalibration({
                ...calibration,
                maxCompactWidth: Number(e.target.value),
              })
            }
            aria-label="Ancho máximo compacto"
            className="w-full accent-[#D71921] cursor-pointer"
          />
        </div>

        <div className="flex items-center justify-between pt-2 border-t border-[#26262B]">
          <div className="flex items-center gap-2">
            <Lock className="w-3.5 h-3.5 text-[#9CA3AF]" />
            <span className="text-xs text-[#D4D4D8]">
              Ocultar mensajes en pantalla de bloqueo
            </span>
          </div>
          <button
            type="button"
            onClick={() =>
              onChangeCalibration({
                ...calibration,
                hideOnLockScreen: !calibration.hideOnLockScreen,
              })
            }
            className={`px-3 py-1.5 rounded-lg border text-xs font-medium transition-colors min-h-[34px] ${
              calibration.hideOnLockScreen
                ? 'bg-[#D71921] border-[#D71921] text-white'
                : 'bg-[#0B0B0D] border-[#26262B] text-[#9CA3AF]'
            }`}
          >
            {calibration.hideOnLockScreen ? 'Protegido' : 'Visible'}
          </button>
        </div>

        <div className="pt-2 border-t border-[#26262B] flex items-start gap-2.5 text-xs text-[#9CA3AF]">
          <ShieldCheck className="w-4 h-4 text-[#16A34A] shrink-0 mt-0.5" />
          <p className="leading-relaxed">
            La app Android no solicita permiso de Internet, no guarda tus chats en disco y se ejecuta 100% en memoria local.
          </p>
        </div>
      </div>
    </div>
  );
};
