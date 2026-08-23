import { useEffect, useRef, useState } from 'react'
import { apiGet, importFile } from '../services/api'
import { AsyncNotice } from '../components/AsyncNotice'

type ImportHistory = { file: string; type: string; date: string; records: string; status: string; user: string }

export default function Importaciones() {
  const [selectedFile, setSelectedFile] = useState<File | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [history, setHistory] = useState<ImportHistory[]>([])
  const [historyLoading, setHistoryLoading] = useState(true)
  const [historyError, setHistoryError] = useState('')
  const fileInput = useRef<HTMLInputElement>(null)

  useEffect(() => { apiGet<any[]>('/importaciones').then((items) => setHistory(items.map((item) => ({ file: item.nombreArchivo, type: 'Juicios evaluativos', date: item.fecha, records: '—', status: 'Completada', user: '—' })))).catch((reason) => setHistoryError(reason instanceof Error ? reason.message : 'No fue posible cargar el historial.')).finally(() => setHistoryLoading(false)) }, [])

  const chooseFile = (file?: File) => {
    setError('')
    if (!file) return
    const fileName = file.name.toLowerCase()
    if (fileName.endsWith('.xlsx') || fileName.endsWith('.xls')) setSelectedFile(file)
    else setError('Selecciona un archivo con formato .XLS o .XLSX.')
  }

  const reviewFile = async () => {
    if (!selectedFile) return
    setLoading(true); setError(''); setSuccess('')
    try {
      const result = await importFile(selectedFile, 'JUICIOS')
      const details = (result.errores ?? []).slice(0, 3).map((item: { fila: number; campo: string; mensaje: string }) => `Fila ${item.fila}: ${item.mensaje}`).join(' | ')
      if (result.filasConError > 0 || (result.totalFilas === 0 && details)) {
        setError(`Validación: ${result.filasValidas} filas válidas y ${result.filasConError} con error. ${details}`)
      } else {
        setSuccess(`Validación completada: ${result.filasValidas} filas válidas y ${result.filasConError} con error.`)
      }
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'No fue posible validar el archivo.')
    } finally { setLoading(false) }
  }

  return <div className="content-wrapper imports-page">
    <section className="page-heading"><div><p className="eyebrow">Carga de información</p><h1>Importaciones</h1><p className="subtitle">Carga el reporte de juicios evaluativos generado por Sofía Plus.</p></div></section>
    <AsyncNotice loading={loading} error={error} success={success} /><AsyncNotice loading={historyLoading} error={historyError} />
    <section className="import-layout">
      <article className="panel upload-panel">
        <div className="panel-heading"><div><h3>Nueva importación</h3><p>El sistema utiliza la estructura oficial del reporte de juicios.</p></div></div>
        <div className="import-type-row"><div className="import-type selected"><span className="type-icon purple">J</span><span><strong>Reporte de juicios evaluativos</strong><small>Formato oficial de Sofía Plus</small></span></div></div>
        <div className={`drop-zone ${selectedFile ? 'has-file' : ''}`} onClick={() => fileInput.current?.click()} onDragOver={(event) => event.preventDefault()} onDrop={(event) => { event.preventDefault(); chooseFile(event.dataTransfer.files[0]) }}>
          <input ref={fileInput} type="file" accept=".xls,.xlsx" hidden onChange={(event) => chooseFile(event.target.files?.[0])} />
          <div className="upload-icon">↑</div>
          {selectedFile ? <><strong>{selectedFile.name}</strong><span>{(selectedFile.size / 1024).toFixed(1)} KB · Archivo seleccionado</span><button className="change-file" onClick={(event) => { event.stopPropagation(); setSelectedFile(null) }}>Cambiar archivo</button></> : <><strong>Arrastra el reporte aquí</strong><span>o haz clic para buscarlo en tu computador</span><small>Formatos permitidos: .XLS y .XLSX · Máximo 20 MB</small></>}
        </div>
        <div className="upload-actions"><button className="outline-button" onClick={() => { setSelectedFile(null); setSuccess(''); setError('') }}>Cancelar</button><button className="primary-button" onClick={reviewFile} disabled={!selectedFile || loading}>Continuar con la revisión →</button></div>
      </article>
      <article className="panel import-help-panel"><div className="panel-heading"><div><h3>Columnas del reporte</h3><p>El archivo debe conservar la estructura oficial.</p></div></div><ul className="help-list"><li><span>1</span><div><strong>Encabezado del reporte</strong><p>Incluye la información de la ficha y del programa.</p></div></li><li><span>2</span><div><strong>Datos del aprendiz</strong><p>Tipo, número de documento, nombres, apellidos y estado.</p></div></li><li><span>3</span><div><strong>Juicio evaluativo</strong><p>Competencia, resultado, juicio, fecha y funcionario.</p></div></li></ul></article>
    </section>
    <section className="panel import-history-panel"><div className="panel-heading"><div><h3>Historial de importaciones</h3><p>Archivos procesados en el sistema.</p></div></div><div className="table-wrap"><table className="imports-table"><thead><tr><th>Archivo</th><th>Tipo</th><th>Fecha de carga</th><th>Registros</th><th>Estado</th><th>Usuario</th><th /></tr></thead><tbody>{history.map((item) => <tr key={item.file}><td><div className="file-cell"><span className="file-icon">X</span><strong>{item.file}</strong></div></td><td>{item.type}</td><td>{item.date}</td><td>{item.records}</td><td><span className="status-pill">{item.status}</span></td><td>{item.user}</td><td><button className="row-action">→</button></td></tr>)}</tbody></table></div>{!historyLoading && history.length === 0 && <div className="empty-state">Aún no hay importaciones registradas.</div>}</section>
  </div>
}
