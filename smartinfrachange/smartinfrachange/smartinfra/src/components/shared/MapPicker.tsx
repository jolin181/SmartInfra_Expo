import { useEffect, useState } from 'react';
import { MapContainer, TileLayer, Marker, useMapEvents, useMap } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';

const DEFAULT_CENTER: [number, number] = [13.0827, 80.2707];

const pinIcon = L.divIcon({
  className: '',
  html: `<div style="width:28px;height:28px;background:#34C759;border-radius:50%;border:3px solid white;box-shadow:0 3px 10px rgba(0,0,0,0.3);position:relative"><div style="position:absolute;bottom:-8px;left:50%;transform:translateX(-50%);width:0;height:0;border-left:6px solid transparent;border-right:6px solid transparent;border-top:8px solid #34C759"></div></div>`,
  iconSize: [28, 28],
  iconAnchor: [14, 14],
});

function ClickHandler({ onPick }: { onPick: (lat: number, lng: number) => void }) {
  useMapEvents({
    click(e) {
      onPick(e.latlng.lat, e.latlng.lng);
    },
  });
  return null;
}

function FlyTo({ lat, lng }: { lat: number; lng: number }) {
  const map = useMap();
  useEffect(() => {
    map.flyTo([lat, lng], Math.max(map.getZoom(), 14), { duration: 0.5 });
  }, [lat, lng, map]);
  return null;
}

interface Props {
  latitude: number | null;
  longitude: number | null;
  onChange: (lat: number, lng: number) => void;
}

export default function MapPicker({ latitude, longitude, onChange }: Props) {
  const [position, setPosition] = useState<[number, number] | null>(
    latitude != null && longitude != null ? [latitude, longitude] : null
  );

  useEffect(() => {
    if (latitude != null && longitude != null) {
      setPosition([latitude, longitude]);
    }
  }, [latitude, longitude]);

  const handlePick = (lat: number, lng: number) => {
    const roundedLat = Math.round(lat * 10000) / 10000;
    const roundedLng = Math.round(lng * 10000) / 10000;
    setPosition([roundedLat, roundedLng]);
    onChange(roundedLat, roundedLng);
  };

  return (
    <div className="space-y-2">
      <p style={{ fontSize: '13px', color: '#8E8E93' }}>
        Click on the map to pick a location
      </p>
      <div style={{ height: '220px', borderRadius: '12px', overflow: 'hidden', border: '1px solid rgba(0,0,0,0.06)' }}>
        <MapContainer
          center={position || DEFAULT_CENTER}
          zoom={position ? 14 : 11}
          className="h-full w-full"
          style={{ background: '#F2F2F7', cursor: 'crosshair' }}
          preferCanvas={true}
        >
          <TileLayer
            url="https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png"
            attribution='&copy; OpenStreetMap'
          />
          <ClickHandler onPick={handlePick} />
          {position && (
            <>
              <Marker position={position} icon={pinIcon} />
              <FlyTo lat={position[0]} lng={position[1]} />
            </>
          )}
        </MapContainer>
      </div>
      {position && (
        <p style={{ fontSize: '12px', color: '#34C759', fontWeight: 500 }}>
          Selected: {position[0]}, {position[1]}
        </p>
      )}
    </div>
  );
}
