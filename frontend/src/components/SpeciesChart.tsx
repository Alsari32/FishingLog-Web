import { Bar, BarChart, LabelList, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { SPECIES_NAMES } from '../species'
import type { SpeciesCount } from '../types'

interface Props {
  counts: SpeciesCount[]
}

// One bar for each species, with the most caught on top
export default function SpeciesChart({ counts }: Props) {
  const rows = counts.map(({ species, count }) => ({ name: SPECIES_NAMES[species], count }))

  return (
    <>
      <div aria-hidden="true">
        <ResponsiveContainer width="100%" height={rows.length * 40 + 10}>
          <BarChart
            accessibilityLayer={false}
            data={rows}
            layout="vertical"
            margin={{ top: 0, right: 40, bottom: 0, left: 0 }}
          >
            {/* The number at the end of each bar replaces the axis along the bottom */}
            <XAxis type="number" allowDecimals={false} hide />
            <YAxis
              type="category"
              dataKey="name"
              width={130}
              interval={0}
              tickLine={false}
              axisLine={{ stroke: '#d5dee0' }}
              tick={{ fill: '#17272c', fontSize: 14 }}
            />
            <Tooltip cursor={{ fill: '#f3f6f6' }} />
            <Bar
              dataKey="count"
              name="Fish"
              fill="#0f5c6e"
              barSize={20}
              radius={[0, 4, 4, 0]}
              isAnimationActive={false}
            >
              <LabelList dataKey="count" position="right" fill="#17272c" fontSize={14} />
            </Bar>
          </BarChart>
        </ResponsiveContainer>
      </div>

      {/* The same numbers for screen readers, which can't read the bars */}
      <table className="only-for-screen-readers">
        <caption>Fish by species</caption>
        <thead>
          <tr>
            <th scope="col">Species</th>
            <th scope="col">Fish</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={row.name}>
              <th scope="row">{row.name}</th>
              <td>{row.count}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  )
}
