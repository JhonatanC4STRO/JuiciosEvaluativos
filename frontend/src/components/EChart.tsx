import { useEffect, useRef } from 'react'
import * as echarts from 'echarts/core'
import type { EChartsOption } from 'echarts'
import { BarChart, LineChart, ScatterChart, TreemapChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([BarChart, LineChart, ScatterChart, TreemapChart, GridComponent, LegendComponent, TooltipComponent, CanvasRenderer])

export default function EChart({ option, onClick, className = '' }: {
  option: EChartsOption
  onClick?: (params: any) => void
  className?: string
}) {
  const container = useRef<HTMLDivElement>(null)
  useEffect(() => {
    if (!container.current) return
    const chart = echarts.init(container.current)
    chart.setOption(option)
    if (onClick) chart.on('click', onClick)
    const resize = () => chart.resize()
    window.addEventListener('resize', resize)
    const observer = new ResizeObserver(resize)
    observer.observe(container.current)
    return () => { observer.disconnect(); window.removeEventListener('resize', resize); chart.dispose() }
  }, [option, onClick])
  return <div className={`advanced-chart ${className}`} ref={container} />
}
