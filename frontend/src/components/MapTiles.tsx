import 'leaflet/dist/leaflet.css'
import { useEffect } from 'react'
import { TileLayer, useMap } from 'react-leaflet'

// The pictures that make up the map. OpenStreetMap is free, but it has to be credited
export default function MapTiles() {
  const map = useMap()

  // Gives the map a name for screen readers
  useEffect(() => {
    map.getContainer().setAttribute('role', 'region')
    map.getContainer().setAttribute('aria-label', 'Map')
  }, [map])

  return (
    <TileLayer
      url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
      maxZoom={19}
      attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    />
  )
}
