import { CircleMarker, MapContainer } from 'react-leaflet'
import { markerStyle, toLatLng } from '../map'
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
      <CircleMarker center={toLatLng(spot)} {...markerStyle} />
    </MapContainer>
  )
}
