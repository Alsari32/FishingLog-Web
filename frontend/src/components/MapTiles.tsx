import 'leaflet/dist/leaflet.css'
import { TileLayer } from 'react-leaflet'

// The pictures that make up the map. OpenStreetMap is free, but it has to be credited
export default function MapTiles() {
  return (
    <TileLayer
      url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
      maxZoom={19}
      attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    />
  )
}
