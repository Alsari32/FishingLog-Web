import { SPECIES_NAMES, type Species } from '../species'
import Field from './Field'

// Inputs always hold text, so the numbers stay text until the trip is saved
export interface FishDraft {
  key: number
  species: Species | ''
  weightLbs: string
  sizeInches: string
  bait: string
}

interface Props {
  fish: FishDraft
  number: number
  errors: Record<string, string>
  onChange: (fish: FishDraft) => void
  onRemove: () => void
}

export default function FishForm({ fish, number, errors, onChange, onRemove }: Props) {
  return (
    <fieldset className="fish-form">
      <legend>Fish {number}</legend>
      <Field label="Species" error={errors.species}>
        <select
          value={fish.species}
          onChange={(e) => onChange({ ...fish, species: e.target.value as Species | '' })}
        >
          <option value="">Select…</option>
          {Object.entries(SPECIES_NAMES).map(([species, name]) => (
            <option key={species} value={species}>
              {name}
            </option>
          ))}
        </select>
      </Field>
      <Field label="Weight (lb)" error={errors.weightLbs}>
        <input
          type="number"
          step="any"
          value={fish.weightLbs}
          onChange={(e) => onChange({ ...fish, weightLbs: e.target.value })}
        />
      </Field>
      <Field label="Size (in)" error={errors.sizeInches}>
        <input
          type="number"
          step="any"
          value={fish.sizeInches}
          onChange={(e) => onChange({ ...fish, sizeInches: e.target.value })}
        />
      </Field>
      <Field label="Bait" error={errors.bait}>
        <input
          maxLength={100}
          value={fish.bait}
          onChange={(e) => onChange({ ...fish, bait: e.target.value })}
        />
      </Field>
      <button type="button" onClick={onRemove} aria-label={`Remove fish ${number}`}>
        Remove
      </button>
    </fieldset>
  )
}
