import { useEffect, useMemo, memo } from 'react';
import { MapContainer, TileLayer, Marker, Popup, useMap } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import type { InfrastructureAsset } from '../../types/database';

const DEFAULT_CENTER: [number, number] = [13.0827, 80.2707];

const ICON_CACHE: Record<string, L.DivIcon> = {};

function getIcon(condition: string) {
  if (ICON_CACHE[condition]) return ICON_CACHE[condition];
  const colors: Record<string, string> = { Good: '#10b981', Moderate: '#f59e0b', Poor: '#ef4444' };
  const color = colors[condition] || '#6b7280';
  const icon = L.divIcon({
    className: '',
    html: `<div style="background:${color};width:22px;height:22px;border-radius:50%;border:2px solid white;box-shadow:0 2px 4px rgba(0,0,0,0.25)"></div>`,
    iconSize: [22, 22],
    iconAnchor: [11, 11],
  });
  ICON_CACHE[condition] = icon;
  return icon;
}

function toNum(v: unknown): number | null {
  if (v == null || v === '') return null;
  const n = Number(v);
  return Number.isFinite(n) ? n : null;
}

const FitBounds = memo(function FitBounds({ assets }: { assets: InfrastructureAsset[] }) {
  const map = useMap();
  useEffect(() => {
    if (assets.length === 1) {
      const lat = toNum(assets[0].latitude)!;
      const lng = toNum(assets[0].longitude)!;
      map.setView([lat, lng], 14, { animate: false });
    } else if (assets.length > 1) {
      const points = assets.map((a) => [toNum(a.latitude)!, toNum(a.longitude)!] as [number, number]);
      map.fitBounds(L.latLngBounds(points), { padding: [30, 30], maxZoom: 15, animate: false });
    }
  }, [map, assets.length]);
  return null;
});

interface Props {
  assets: InfrastructureAsset[];
  height?: string;
}

export default function AssetMap({ assets, height = '400px' }: Props) {
  const withCoords = useMemo(
    () => assets.filter((a) => toNum(a.latitude) != null && toNum(a.longitude) != null),
    [assets]
  );

  if (withCoords.length === 0) {
    return (
      <div className="bg-white/60 border border-black/5 rounded-xl flex items-center justify-center text-slate-500 backdrop-blur-xl" style={{ height }}>
        Add latitude & longitude to assets to see them on the map
      </div>
    );
  }

  return (
    <div className="rounded-xl overflow-hidden border border-slate-700 map-root" style={{ height }}>
      <MapContainer
        center={DEFAULT_CENTER}
        zoom={11}
        className="h-full w-full"
        style={{ background: '#F2F2F7' }}
        preferCanvas={true}
        zoomAnimation={false}
        markerZoomAnimation={false}
      >
        <TileLayer
          attribution='&copy; OpenStreetMap'
          url="https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png"
          updateWhenZooming={false}
          updateWhenIdle={true}
          keepBuffer={4}
        />
        <FitBounds assets={withCoords} />
        {withCoords.map((a) => (
          <Marker
            key={a._id}
            position={[toNum(a.latitude)!, toNum(a.longitude)!]}
            icon={getIcon(a.condition)}
          >
            <Popup>
              <div style={{ fontSize: '13px', color: '#1C1C1E' }}>
                <p style={{ fontWeight: 600 }}>{a.assetId} – {a.type}</p>
                <p>{a.location}</p>
                <p>Zone: {a.zone} · {a.condition} · {a.priorityLevel}</p>
              </div>
            </Popup>
          </Marker>
        ))}
      </MapContainer>
    </div>
  );
}
