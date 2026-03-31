import React, { useState, useEffect, useRef } from 'react'

/* ============================================
   NATIVE SVG CHART COMPONENTS
   Zero external dependencies — pure React + SVG
   ============================================ */

// === ANIMATED COUNTER ===
export function AnimatedCounter({ value, duration = 1500, prefix = '', suffix = '', style = {} }) {
  const [display, setDisplay] = useState(0)
  useEffect(() => {
    let start = 0, startTime = null
    const step = (ts) => {
      if (!startTime) startTime = ts
      const progress = Math.min((ts - startTime) / duration, 1)
      const eased = 1 - Math.pow(1 - progress, 3)
      setDisplay(Math.floor(eased * value))
      if (progress < 1) requestAnimationFrame(step)
    }
    requestAnimationFrame(step)
  }, [value, duration])
  return <span style={{ fontVariantNumeric: 'tabular-nums', ...style }}>{prefix}{display.toLocaleString()}{suffix}</span>
}

// === PIE CHART ===
export function PieChart({ data, size = 200, innerRadius = 0, showLabels = true, showLegend = true, animate = true }) {
  const [animProgress, setAnimProgress] = useState(animate ? 0 : 1)
  useEffect(() => {
    if (!animate) return
    let start = null
    const step = (ts) => {
      if (!start) start = ts
      const p = Math.min((ts - start) / 800, 1)
      setAnimProgress(1 - Math.pow(1 - p, 3))
      if (p < 1) requestAnimationFrame(step)
    }
    requestAnimationFrame(step)
  }, [animate])

  const total = data.reduce((a, d) => a + d.value, 0)
  if (total === 0) return <div style={{ width: size, height: size, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--text-muted)', fontSize: 12 }}>No data</div>

  const cx = size / 2, cy = size / 2, r = size / 2 - 4, ir = innerRadius
  let cumAngle = -Math.PI / 2

  const slices = data.map((d, i) => {
    const angle = (d.value / total) * 2 * Math.PI * animProgress
    const startAngle = cumAngle
    const endAngle = cumAngle + angle
    cumAngle = endAngle

    const x1 = cx + r * Math.cos(startAngle)
    const y1 = cy + r * Math.sin(startAngle)
    const x2 = cx + r * Math.cos(endAngle)
    const y2 = cy + r * Math.sin(endAngle)
    const largeArc = angle > Math.PI ? 1 : 0

    let path
    if (ir > 0) {
      const ix1 = cx + ir * Math.cos(startAngle)
      const iy1 = cy + ir * Math.sin(startAngle)
      const ix2 = cx + ir * Math.cos(endAngle)
      const iy2 = cy + ir * Math.sin(endAngle)
      path = `M${ix1},${iy1} L${x1},${y1} A${r},${r} 0 ${largeArc} 1 ${x2},${y2} L${ix2},${iy2} A${ir},${ir} 0 ${largeArc} 0 ${ix1},${iy1}Z`
    } else {
      path = `M${cx},${cy} L${x1},${y1} A${r},${r} 0 ${largeArc} 1 ${x2},${y2}Z`
    }

    const midAngle = startAngle + angle / 2
    const labelR = r * 0.65
    const lx = cx + labelR * Math.cos(midAngle)
    const ly = cy + labelR * Math.sin(midAngle)
    const pct = ((d.value / total) * 100).toFixed(0)

    return (
      <g key={i}>
        <path d={path} fill={d.color} stroke="var(--bg-primary)" strokeWidth="2" style={{ transition: 'opacity 0.3s', cursor: 'pointer' }}>
          <title>{d.label}: {d.value} ({pct}%)</title>
        </path>
        {showLabels && angle > 0.3 && (
          <text x={lx} y={ly} textAnchor="middle" dominantBaseline="central" fill="#fff" fontSize="11" fontWeight="700">
            {pct}%
          </text>
        )}
      </g>
    )
  })

  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: 16, flexWrap: 'wrap' }}>
      <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`}>{slices}</svg>
      {showLegend && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
          {data.map((d, i) => (
            <div key={i} style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 11 }}>
              <div style={{ width: 10, height: 10, borderRadius: 2, background: d.color, flexShrink: 0 }} />
              <span style={{ color: 'var(--text-muted)' }}>{d.label}</span>
              <span style={{ fontWeight: 700, color: 'var(--text-primary)', marginLeft: 'auto' }}>{d.value.toLocaleString()}</span>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

// === DONUT CHART (with center label) ===
export function DonutChart({ data, size = 180, thickness = 28, centerLabel = '', centerValue = '' }) {
  return (
    <div style={{ position: 'relative' }}>
      <PieChart data={data} size={size} innerRadius={size / 2 - thickness - 4} showLabels={false} showLegend={false} />
      {(centerLabel || centerValue) && (
        <div style={{ position: 'absolute', top: '50%', left: size / 2, transform: 'translate(-50%, -50%)', textAlign: 'center' }}>
          <div style={{ fontSize: 22, fontWeight: 800, color: 'var(--text-primary)' }}>{centerValue}</div>
          <div style={{ fontSize: 10, color: 'var(--text-muted)' }}>{centerLabel}</div>
        </div>
      )}
    </div>
  )
}

// === BAR CHART ===
export function BarChart({ data, height = 200, barColor, showValues = true, horizontal = false, animate = true }) {
  const [animProgress, setAnimProgress] = useState(animate ? 0 : 1)
  useEffect(() => {
    if (!animate) return
    let start = null
    const step = (ts) => {
      if (!start) start = ts
      const p = Math.min((ts - start) / 600, 1)
      setAnimProgress(1 - Math.pow(1 - p, 3))
      if (p < 1) requestAnimationFrame(step)
    }
    requestAnimationFrame(step)
  }, [animate])

  const maxVal = Math.max(...data.map(d => d.value), 1)

  if (horizontal) {
    return (
      <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
        {data.map((d, i) => (
          <div key={i} style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <div style={{ width: 80, fontSize: 11, color: 'var(--text-muted)', textAlign: 'right', flexShrink: 0 }}>{d.label}</div>
            <div style={{ flex: 1, height: 20, background: 'var(--bg-primary)', borderRadius: 4, overflow: 'hidden' }}>
              <div style={{
                width: `${(d.value / maxVal) * 100 * animProgress}%`, height: '100%',
                background: d.color || barColor || 'var(--primary-500)', borderRadius: 4,
                transition: 'width 0.6s ease', display: 'flex', alignItems: 'center', justifyContent: 'flex-end', paddingRight: 6,
              }}>
                {showValues && <span style={{ fontSize: 10, fontWeight: 700, color: '#fff' }}>{d.value.toLocaleString()}</span>}
              </div>
            </div>
          </div>
        ))}
      </div>
    )
  }

  const barW = Math.max(16, Math.min(36, 400 / data.length))
  const gap = Math.max(4, Math.min(12, 200 / data.length))

  return (
    <div style={{ width: '100%' }}>
      <svg width="100%" height={height} viewBox={`0 0 ${data.length * (barW + gap) + gap} ${height}`}>
        {data.map((d, i) => {
          const barH = (d.value / maxVal) * (height - 30) * animProgress
          const x = gap + i * (barW + gap)
          const y = height - 20 - barH
          return (
            <g key={i}>
              <rect x={x} y={y} width={barW} height={barH} rx="4" fill={d.color || barColor || '#3b82f6'}>
                <title>{d.label}: {d.value}</title>
              </rect>
              {showValues && barH > 18 && (
                <text x={x + barW/2} y={y + 14} textAnchor="middle" fill="#fff" fontSize="9" fontWeight="700">{d.value}</text>
              )}
              <text x={x + barW/2} y={height - 4} textAnchor="middle" fill="var(--text-muted, #888)" fontSize="9">{d.label}</text>
            </g>
          )
        })}
      </svg>
    </div>
  )
}

// === SPARKLINE ===
export function SparkLine({ data, width = 120, height = 32, color = '#3b82f6', fill = true }) {
  if (!data || data.length < 2) return null
  const max = Math.max(...data), min = Math.min(...data)
  const range = max - min || 1
  const points = data.map((v, i) => {
    const x = (i / (data.length - 1)) * width
    const y = height - ((v - min) / range) * (height - 4) - 2
    return `${x},${y}`
  }).join(' ')

  return (
    <svg width={width} height={height} style={{ display: 'block' }}>
      {fill && (
        <polygon
          points={`0,${height} ${points} ${width},${height}`}
          fill={`${color}20`}
        />
      )}
      <polyline points={points} fill="none" stroke={color} strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
      <circle cx={(data.length - 1) / (data.length - 1) * width} cy={height - ((data[data.length-1] - min) / range) * (height - 4) - 2} r="3" fill={color} />
    </svg>
  )
}

// === AREA CHART ===
export function AreaChart({ data, width = 400, height = 160, color = '#3b82f6', showGrid = true, showLabels = true }) {
  if (!data || data.length < 2) return null
  const values = data.map(d => d.value)
  const max = Math.max(...values), min = 0
  const range = max - min || 1
  const padL = 36, padR = 8, padT = 8, padB = showLabels ? 24 : 8
  const cw = width - padL - padR, ch = height - padT - padB

  const points = data.map((d, i) => {
    const x = padL + (i / (data.length - 1)) * cw
    const y = padT + ch - ((d.value - min) / range) * ch
    return { x, y }
  })

  const linePath = points.map((p, i) => `${i === 0 ? 'M' : 'L'}${p.x},${p.y}`).join(' ')
  const areaPath = `${linePath} L${points[points.length-1].x},${padT + ch} L${points[0].x},${padT + ch}Z`

  const gridLines = [0, 0.25, 0.5, 0.75, 1].map(frac => {
    const y = padT + ch * (1 - frac)
    const val = Math.round(min + range * frac)
    return { y, val }
  })

  return (
    <svg width="100%" height={height} viewBox={`0 0 ${width} ${height}`} preserveAspectRatio="xMidYMid meet">
      {showGrid && gridLines.map((g, i) => (
        <g key={i}>
          <line x1={padL} y1={g.y} x2={width - padR} y2={g.y} stroke="var(--border, #333)" strokeWidth="0.5" />
          <text x={padL - 4} y={g.y + 3} textAnchor="end" fill="var(--text-muted, #888)" fontSize="9">{g.val}</text>
        </g>
      ))}
      <path d={areaPath} fill={`${color}18`} />
      <path d={linePath} fill="none" stroke={color} strokeWidth="2" strokeLinecap="round" />
      {points.map((p, i) => <circle key={i} cx={p.x} cy={p.y} r="3" fill={color} />)}
      {showLabels && data.map((d, i) => {
        if (data.length > 12 && i % 2 !== 0 && i !== data.length - 1) return null
        const x = padL + (i / (data.length - 1)) * cw
        return <text key={i} x={x} y={height - 4} textAnchor="middle" fill="var(--text-muted, #888)" fontSize="9">{d.label}</text>
      })}
    </svg>
  )
}

// === GAUGE CHART ===
export function GaugeChart({ value, max = 100, size = 160, label = '', thresholds = [
  { limit: 50, color: '#ef4444' }, { limit: 75, color: '#f59e0b' }, { limit: 100, color: '#10b981' }
]}) {
  const [animVal, setAnimVal] = useState(0)
  useEffect(() => {
    let start = null
    const step = (ts) => {
      if (!start) start = ts
      const p = Math.min((ts - start) / 1000, 1)
      setAnimVal(value * (1 - Math.pow(1 - p, 3)))
      if (p < 1) requestAnimationFrame(step)
    }
    requestAnimationFrame(step)
  }, [value])

  const color = thresholds.reduce((c, t) => animVal <= t.limit ? (c || t.color) : c, null) || thresholds[thresholds.length-1].color
  const cx = size / 2, cy = size / 2 + 10, r = size / 2 - 12
  const startAngle = Math.PI * 0.8, endAngle = Math.PI * 2.2
  const totalArc = endAngle - startAngle
  const valueAngle = startAngle + (animVal / max) * totalArc

  const arcPath = (angle) => {
    const x = cx + r * Math.cos(angle)
    const y = cy + r * Math.sin(angle)
    return { x, y }
  }

  const start = arcPath(startAngle)
  const end = arcPath(valueAngle)
  const bgEnd = arcPath(endAngle)
  const largeArc = valueAngle - startAngle > Math.PI ? 1 : 0
  const bgLargeArc = totalArc > Math.PI ? 1 : 0

  return (
    <div style={{ textAlign: 'center' }}>
      <svg width={size} height={size * 0.7} viewBox={`0 0 ${size} ${size * 0.75}`}>
        <path d={`M${start.x},${start.y} A${r},${r} 0 ${bgLargeArc} 1 ${bgEnd.x},${bgEnd.y}`}
          fill="none" stroke="var(--bg-primary, #1e293b)" strokeWidth="14" strokeLinecap="round" />
        {animVal > 0 && (
          <path d={`M${start.x},${start.y} A${r},${r} 0 ${largeArc} 1 ${end.x},${end.y}`}
            fill="none" stroke={color} strokeWidth="14" strokeLinecap="round" />
        )}
        <text x={cx} y={cy - 5} textAnchor="middle" fill="var(--text-primary, #fff)" fontSize="26" fontWeight="800">
          {Math.round(animVal)}
        </text>
        {label && <text x={cx} y={cy + 14} textAnchor="middle" fill="var(--text-muted, #888)" fontSize="10">{label}</text>}
      </svg>
    </div>
  )
}

// === PROGRESS RING ===
export function ProgressRing({ value, max = 100, size = 60, strokeWidth = 6, color = '#3b82f6', label = '' }) {
  const r = (size - strokeWidth) / 2
  const circumference = 2 * Math.PI * r
  const offset = circumference - (value / max) * circumference

  return (
    <div style={{ position: 'relative', width: size, height: size }}>
      <svg width={size} height={size}>
        <circle cx={size/2} cy={size/2} r={r} fill="none" stroke="var(--bg-primary, #1e293b)" strokeWidth={strokeWidth} />
        <circle cx={size/2} cy={size/2} r={r} fill="none" stroke={color} strokeWidth={strokeWidth}
          strokeDasharray={circumference} strokeDashoffset={offset} strokeLinecap="round"
          style={{ transition: 'stroke-dashoffset 1s ease', transform: 'rotate(-90deg)', transformOrigin: '50% 50%' }} />
      </svg>
      <div style={{ position: 'absolute', top: '50%', left: '50%', transform: 'translate(-50%, -50%)', fontSize: 12, fontWeight: 700, color: 'var(--text-primary, #fff)' }}>
        {label || `${Math.round((value/max)*100)}%`}
      </div>
    </div>
  )
}
