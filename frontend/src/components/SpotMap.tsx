import { MapContainer, Marker } from 'react-leaflet'
import { spotIcon, toLatLng } from '../map'
import type { Spot } from '../types'
import MapTiles from './MapTiles'

interface Props {
  spot: Spot
}

// Shows one saved spot
export default function SpotMap({ spot }: Props) {
  return (
    <MapContainer center={toLatLng(spot)} zoom={13} scrollWheelZoom={false} className="map">
      <MapTiles />
      <Marker position={toLatLng(spot)} icon={spotIcon} interactive={false} keyboard={false} />
    </MapContainer>
  )
}
