import React, {useMemo, useState} from 'react';
import {Check, Copy, Download, FileCode2, FolderGit2} from 'lucide-react';
import {buildAndroidRepoFiles} from '../data/androidRepoCatalog';

interface AndroidRepoExplorerProps {
  onDownloadZip: () => void;
}

export const AndroidRepoExplorer: React.FC<AndroidRepoExplorerProps> = ({
  onDownloadZip,
}) => {
  const files = useMemo(() => buildAndroidRepoFiles(), []);
  const [selectedPath, setSelectedPath] = useState(files[6]?.path ?? files[0].path);
  const [copiedPath, setCopiedPath] = useState<string | null>(null);

  const activeFile = files.find((f) => f.path === selectedPath) ?? files[0];

  const handleCopyFile = async () => {
    try {
      await navigator.clipboard.writeText(activeFile.content);
      setCopiedPath(activeFile.path);
      setTimeout(() => setCopiedPath(null), 1800);
    } catch {
      // Clipboard blocked in restricted contexts
    }
  };

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-wrap items-center justify-between gap-4 border-b border-[#26262B] pb-4">
        <div>
          <h2 className="text-lg font-semibold text-[#F4F4F5] tracking-tight">
            Proyecto Android Nativo · Nothing Notch (/android)
          </h2>
          <p className="text-xs text-[#9CA3AF] mt-0.5 tabular-nums">
            Kotlin 2.0 · Jetpack Compose · Android SDK 35 · Sin Glyph · Sin permiso Internet · {files.length} archivos
          </p>
        </div>

        <button
          type="button"
          onClick={onDownloadZip}
          className="px-4 py-2 rounded-lg bg-[#D71921] hover:bg-[#b8151c] text-white text-xs font-medium flex items-center gap-2 transition-colors whitespace-nowrap shrink-0 min-h-[40px]"
        >
          <Download className="w-4 h-4" />
          Descargar Proyecto Android (.zip)
        </button>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        <div className="lg:col-span-4 bg-[#141417] border border-[#26262B] rounded-2xl overflow-hidden">
          <div className="px-4 py-3 border-b border-[#26262B] flex items-center gap-2 text-xs font-medium text-[#D4D4D8]">
            <FolderGit2 className="w-4 h-4 text-[#D71921]" />
            Archivos del repositorio Android
          </div>
          <div className="divide-y divide-[#1E1E24]">
            {files.map((file) => {
              const shortName = file.path.replace('android/', '');
              const isSelected = file.path === activeFile.path;
              return (
                <button
                  key={file.path}
                  type="button"
                  onClick={() => setSelectedPath(file.path)}
                  className={`w-full text-left px-4 py-3 flex items-start gap-2.5 transition-colors ${
                    isSelected
                      ? 'bg-[#1D1D24] text-[#F4F4F5]'
                      : 'text-[#A1A1AA] hover:bg-[#18181D] hover:text-[#F4F4F5]'
                  }`}
                >
                  <FileCode2
                    className={`w-4 h-4 mt-0.5 shrink-0 ${
                      isSelected ? 'text-[#D71921]' : 'text-[#71717A]'
                    }`}
                  />
                  <div className="min-w-0 flex-1">
                    <div className="font-mono text-xs truncate">{shortName}</div>
                    <div className="text-[11px] text-[#71717A] truncate mt-0.5">
                      {file.summary}
                    </div>
                  </div>
                </button>
              );
            })}
          </div>
        </div>

        <div className="lg:col-span-8 bg-[#141417] border border-[#26262B] rounded-2xl overflow-hidden flex flex-col">
          <div className="px-5 py-3.5 border-b border-[#26262B] flex flex-wrap items-center justify-between gap-3">
            <div className="min-w-0">
              <div className="font-mono text-xs text-[#F4F4F5] truncate">
                {activeFile.path}
              </div>
              <div className="text-[11px] text-[#9CA3AF] mt-0.5">
                {activeFile.summary}
              </div>
            </div>
            <button
              type="button"
              onClick={handleCopyFile}
              className="px-3 py-1.5 rounded-lg bg-[#1C1C21] border border-[#2C2C34] text-xs font-medium text-[#F4F4F5] hover:border-[#D71921] flex items-center gap-1.5 transition-colors whitespace-nowrap shrink-0 min-h-[36px]"
            >
              {copiedPath === activeFile.path ? (
                <>
                  <Check className="w-3.5 h-3.5 text-[#16A34A]" />
                  Copiado
                </>
              ) : (
                <>
                  <Copy className="w-3.5 h-3.5" />
                  Copiar archivo
                </>
              )}
            </button>
          </div>

          <pre className="p-5 overflow-auto max-h-[540px] bg-[#0B0B0D] font-mono text-xs leading-relaxed text-[#E4E4E7] tabular-nums">
            {activeFile.content}
          </pre>
        </div>
      </div>

      <div className="bg-[#141417] border border-[#26262B] rounded-2xl p-5 grid grid-cols-1 md:grid-cols-3 gap-6">
        <div>
          <div className="text-xs font-semibold text-[#F4F4F5]">01. Sube el proyecto a GitHub</div>
          <p className="text-xs text-[#9CA3AF] mt-1 leading-relaxed">
            Pulsa el botón <span className="font-mono text-[#D4D4D8]">GitHub</span> en el chat para crear tu repositorio. El botón de arriba solo descarga el código fuente en ZIP para Android Studio.
          </p>
        </div>
        <div>
          <div className="text-xs font-semibold text-[#F4F4F5]">02. Descarga el APK en Releases</div>
          <p className="text-xs text-[#9CA3AF] mt-1 leading-relaxed">
            Espera 2 minutos tras subir a GitHub, entra a la sección <span className="font-mono text-[#D4D4D8]">Releases</span> de tu repositorio (o a <span className="font-mono text-[#D4D4D8]">Actions</span>) y descarga directo <span className="font-mono text-[#D4D4D8]">NothingNotch-Phone3.apk</span>.
          </p>
        </div>
        <div>
          <div className="text-xs font-semibold text-[#F4F4F5]">03. Instala en tu Nothing Phone (3)</div>
          <p className="text-xs text-[#9CA3AF] mt-1 leading-relaxed">
            Toca <span className="font-mono text-[#D4D4D8]">NothingNotch-Phone3.apk</span> en tu teléfono, acepta instalar apps de orígenes desconocidos y activa los 2 permisos dentro de la app.
          </p>
        </div>
      </div>
    </div>
  );
};
