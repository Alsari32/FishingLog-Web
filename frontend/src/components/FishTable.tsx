import { SPECIES_NAMES } from '../species'
import type { Fish } from '../types'

interface Props {
  fish: Fish[]
}

export default function FishTable({ fish }: Props) {
  if (fish.length === 0) {
    return <p className="muted">No fish on this trip.</p>
  }

  return (
    <div className="table-scroll" role="region" aria-label="Fish" tabIndex={0}>
      <table>
        <thead>
          <tr>
            <th scope="col">Species</th>
            <th scope="col" className="number">
              Weight (lb)
            </th>
            <th scope="col" className="number">
              Size (in)
            </th>
            <th scope="col">Bait</th>
          </tr>
        </thead>
        <tbody>
          {fish.map((oneFish, index) => (
            <tr key={index}>
              <td>{SPECIES_NAMES[oneFish.species]}</td>
              <td className="number">{oneFish.weightLbs}</td>
              <td className="number">{oneFish.sizeInches}</td>
              <td>{oneFish.bait}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
