import type { AuditLog, Complaint, ComplaintStatus, DashboardAnalytics, InfrastructureAsset } from '../types/database';

const API_BASE = import.meta.env.VITE_API_URL || '/api';
const DEMO_MODE = String(import.meta.env.VITE_DEMO_MODE || '').toLowerCase() === 'true';

function getToken(): string | null {
  return localStorage.getItem('token');
}

type DemoRole = 'citizen' | 'official' | 'superadmin';
type DemoUser = { id: string; email: string; fullName: string; role: DemoRole; password: string };

type StoredComplaint = Omit<Complaint, 'assetId'> & { assetId: string };

const LS = {
  users: 'smartinfra_demo_users',
  assets: 'smartinfra_demo_assets',
  complaints: 'smartinfra_demo_complaints',
  audit: 'smartinfra_demo_audit',
};

function readJson<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

function writeJson(key: string, value: unknown) {
  localStorage.setItem(key, JSON.stringify(value));
}

function nowIso() {
  return new Date().toISOString();
}

function randHex(bytes: number) {
  const buf = new Uint8Array(bytes);
  if (typeof crypto !== 'undefined' && 'getRandomValues' in crypto) crypto.getRandomValues(buf);
  else for (let i = 0; i < buf.length; i++) buf[i] = Math.floor(Math.random() * 256);
  return Array.from(buf, (b) => b.toString(16).padStart(2, '0')).join('');
}

function ensureSeeded() {
  const users = readJson<DemoUser[]>(LS.users, []);
  const assets = readJson<InfrastructureAsset[]>(LS.assets, []);
  const complaints = readJson<StoredComplaint[]>(LS.complaints, []);
  const audit = readJson<AuditLog[]>(LS.audit, []);

  if (users.length && assets.length) {
    if (!users.some((u) => u.email === 'admin@smartinfra.local')) {
      users.push({ id: `u_${randHex(6)}`, email: 'admin@smartinfra.local', fullName: 'Super Admin', role: 'superadmin', password: 'admin123' });
      writeJson(LS.users, users);
    }
    return;
  }

  const seededUsers: DemoUser[] = [
    { id: `u_${randHex(6)}`, email: 'admin@smartinfra.local', fullName: 'Super Admin', role: 'superadmin', password: 'admin123' },
    { id: `u_${randHex(6)}`, email: 'official@smartinfra.local', fullName: 'City Official', role: 'official', password: 'official123' },
    { id: `u_${randHex(6)}`, email: 'citizen@smartinfra.local', fullName: 'Demo Citizen', role: 'citizen', password: 'citizen123' },
  ];

  const CONDITION_W: Record<string, number> = { Good: 1, Moderate: 2, Poor: 3 };
  const scoreToLevel = (score: number) => (score >= 6 ? 'High' : score >= 3 ? 'Medium' : 'Low');
  const computePriority = (condition: string, complaintCount: number) => {
    const score = (CONDITION_W[condition] ?? 2) + complaintCount * 2;
    return { priorityScore: score, priorityLevel: scoreToLevel(score) as InfrastructureAsset['priorityLevel'] };
  };

  const baseCreatedAt = nowIso();
  const seededAssets: InfrastructureAsset[] = [
    {
      _id: `a_${randHex(8)}`,
      assetId: 'AST-1001',
      type: 'Road',
      location: 'Anna Salai near Teynampet',
      zone: 'Central Chennai',
      latitude: 13.0453,
      longitude: 80.2511,
      condition: 'Moderate',
      lastMaintenanceDate: null,
      status: 'Active',
      complaintCount: 1,
      ...computePriority('Moderate', 1),
      createdAt: baseCreatedAt,
    },
    {
      _id: `a_${randHex(8)}`,
      assetId: 'AST-1002',
      type: 'Streetlight',
      location: 'OMR – IT Corridor',
      zone: 'South Chennai',
      latitude: 12.9369,
      longitude: 80.2212,
      condition: 'Poor',
      lastMaintenanceDate: null,
      status: 'Under Maintenance',
      complaintCount: 2,
      ...computePriority('Poor', 2),
      createdAt: baseCreatedAt,
    },
    {
      _id: `a_${randHex(8)}`,
      assetId: 'AST-1003',
      type: 'Water Supply',
      location: 'Kodambakkam Water Tank',
      zone: 'West Chennai',
      latitude: 13.0491,
      longitude: 80.2133,
      condition: 'Good',
      lastMaintenanceDate: null,
      status: 'Active',
      complaintCount: 0,
      ...computePriority('Good', 0),
      createdAt: baseCreatedAt,
    },
    {
      _id: `a_${randHex(8)}`,
      assetId: 'AST-1004',
      type: 'Bridge',
      location: 'Napier Bridge',
      zone: 'Marina',
      latitude: 13.0586,
      longitude: 80.2836,
      condition: 'Moderate',
      lastMaintenanceDate: null,
      status: 'Active',
      complaintCount: 0,
      ...computePriority('Moderate', 0),
      createdAt: baseCreatedAt,
    },
    {
      _id: `a_${randHex(8)}`,
      assetId: 'AST-1005',
      type: 'Hospital',
      location: 'Rajiv Gandhi Government General Hospital',
      zone: 'Park Town',
      latitude: 13.0836,
      longitude: 80.2751,
      condition: 'Good',
      lastMaintenanceDate: null,
      status: 'Active',
      complaintCount: 0,
      ...computePriority('Good', 0),
      createdAt: baseCreatedAt,
    },
  ];

  const citizen = seededUsers.find((u) => u.role === 'citizen')!;
  const firstAsset = seededAssets[0]!;
  const seededComplaints: StoredComplaint[] = [
    {
      _id: `c_${randHex(8)}`,
      complaintId: `CMP-${randHex(4).toUpperCase()}`,
      assetId: firstAsset._id,
      citizenId: citizen.id,
      citizenName: citizen.fullName,
      description: 'Potholes causing traffic slowdown.',
      status: 'Pending',
      photos: [],
      voiceNoteUrl: null,
      feedback: null,
      createdAt: baseCreatedAt,
    },
  ];

  const seededAudit: AuditLog[] = [
    { _id: `l_${randHex(8)}`, action: 'Demo data initialized', performedBy: 'system', details: {}, createdAt: baseCreatedAt },
  ];

  writeJson(LS.users, seededUsers);
  writeJson(LS.assets, seededAssets);
  writeJson(LS.complaints, seededComplaints.length ? seededComplaints : complaints);
  writeJson(LS.audit, seededAudit.length ? seededAudit : audit);
}

function requireUser(): DemoUser {
  ensureSeeded();
  const token = getToken();
  if (!token || !token.startsWith('demo:')) throw new Error('Not authenticated');
  const userId = token.slice('demo:'.length);
  const users = readJson<DemoUser[]>(LS.users, []);
  const u = users.find((x) => x.id === userId);
  if (!u) throw new Error('Session expired. Please sign in again.');
  return u;
}

function computeAnalytics(assets: InfrastructureAsset[], complaints: StoredComplaint[]): DashboardAnalytics {
  const byCondition = { Good: 0, Moderate: 0, Poor: 0 } as DashboardAnalytics['assetsByCondition'];
  let highPriority = 0;
  for (const a of assets) {
    byCondition[a.condition] = (byCondition[a.condition] || 0) + 1;
    if (a.priorityLevel === 'High') highPriority++;
  }
  const totalAssets = assets.length;
  const goodCount = byCondition.Good || 0;
  const cityHealthIndex = totalAssets > 0 ? Math.round((goodCount / totalAssets) * 100) : 0;
  const pendingComplaints = complaints.filter((c) => c.status === 'Pending').length;
  return {
    totalAssets,
    assetsByCondition: byCondition,
    totalComplaints: complaints.length,
    highPriorityAssetCount: highPriority,
    cityHealthIndex,
    pendingComplaints,
  };
}

function computeAssetPriority(condition: InfrastructureAsset['condition'], complaintCount: number) {
  const CONDITION_W: Record<string, number> = { Good: 1, Moderate: 2, Poor: 3 };
  const score = (CONDITION_W[condition] ?? 2) + complaintCount * 2;
  const level = score >= 6 ? 'High' : score >= 3 ? 'Medium' : 'Low';
  return { priorityScore: score, priorityLevel: level as InfrastructureAsset['priorityLevel'] };
}

async function blobToDataUrl(blob: Blob): Promise<string> {
  return await new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onerror = () => reject(new Error('Failed to read attachment'));
    reader.onload = () => resolve(String(reader.result || ''));
    reader.readAsDataURL(blob);
  });
}

function pickOne(form: FormData, key: string): FormDataEntryValue | null {
  const v = form.get(key);
  return v ?? null;
}

async function demoRequest<T>(path: string, options: RequestInit = {}): Promise<T> {
  ensureSeeded();
  const method = (options.method || 'GET').toUpperCase();
  const [pathname, qs] = path.split('?');
  const query = new URLSearchParams(qs || '');

  const users = readJson<DemoUser[]>(LS.users, []);
  const assets = readJson<InfrastructureAsset[]>(LS.assets, []);
  const complaints = readJson<StoredComplaint[]>(LS.complaints, []);
  const audit = readJson<AuditLog[]>(LS.audit, []);

  const saveAll = (next: { users?: DemoUser[]; assets?: InfrastructureAsset[]; complaints?: StoredComplaint[]; audit?: AuditLog[] }) => {
    if (next.users) writeJson(LS.users, next.users);
    if (next.assets) writeJson(LS.assets, next.assets);
    if (next.complaints) writeJson(LS.complaints, next.complaints);
    if (next.audit) writeJson(LS.audit, next.audit);
  };

  const asJsonBody = () => {
    if (!options.body) return {};
    if (typeof options.body === 'string') return JSON.parse(options.body);
    return {};
  };

  // Auth
  if (pathname === '/auth/login' && method === 'POST') {
    const body = asJsonBody() as { email?: string; password?: string };
    const email = String(body.email || '').toLowerCase().trim();
    const password = String(body.password || '');
    const u = users.find((x) => x.email.toLowerCase() === email);
    if (!u || u.password !== password) throw new Error('Invalid email or password');
    const token = `demo:${u.id}`;
    return { token, user: { id: u.id, email: u.email, fullName: u.fullName, role: u.role } } as T;
  }

  if (pathname === '/auth/register' && method === 'POST') {
    const body = asJsonBody() as { email?: string; password?: string; fullName?: string };
    const email = String(body.email || '').toLowerCase().trim();
    const password = String(body.password || '');
    const fullName = String(body.fullName || '').trim();
    if (!email.includes('@')) throw new Error('email: Invalid value');
    if (password.length < 6) throw new Error('password: Invalid value');
    if (!fullName) throw new Error('fullName: Invalid value');
    if (users.some((x) => x.email.toLowerCase() === email)) throw new Error('Email already registered');
    const u: DemoUser = { id: `u_${randHex(8)}`, email, fullName, role: 'citizen', password };
    const nextUsers = [u, ...users];
    saveAll({ users: nextUsers });
    const token = `demo:${u.id}`;
    return { token, user: { id: u.id, email: u.email, fullName: u.fullName, role: u.role } } as T;
  }

  if (pathname === '/auth/me' && method === 'GET') {
    const u = requireUser();
    return { id: u.id, email: u.email, fullName: u.fullName, role: u.role } as T;
  }

  // Assets
  if (pathname === '/assets' && method === 'GET') {
    const zone = query.get('zone') || '';
    const type = query.get('type') || '';
    const filtered = assets.filter((a) => (!zone ? true : a.zone.toLowerCase().includes(zone.toLowerCase())) && (!type ? true : a.type === type));
    return filtered as T;
  }

  if (pathname === '/assets' && method === 'POST') {
    const u = requireUser();
    if (u.role === 'citizen') throw new Error('Forbidden');
    const body = asJsonBody() as Partial<InfrastructureAsset> & Record<string, unknown>;
    const assetId = String(body.assetId || '').trim();
    if (!assetId) throw new Error('assetId is required');
    if (assets.some((a) => a.assetId === assetId)) throw new Error('Asset ID already exists');
    const condition = (body.condition as InfrastructureAsset['condition']) || 'Good';
    const complaintCount = 0;
    const priority = computeAssetPriority(condition, complaintCount);
    const createdAt = nowIso();
    const newAsset: InfrastructureAsset = {
      _id: `a_${randHex(10)}`,
      assetId,
      type: (body.type as InfrastructureAsset['type']) || 'Road',
      location: String(body.location || ''),
      zone: String(body.zone || ''),
      latitude: typeof body.latitude === 'number' ? body.latitude : undefined,
      longitude: typeof body.longitude === 'number' ? body.longitude : undefined,
      condition,
      lastMaintenanceDate: body.lastMaintenanceDate ? String(body.lastMaintenanceDate) : null,
      status: (body.status as InfrastructureAsset['status']) || 'Active',
      complaintCount,
      ...priority,
      createdAt,
    };
    const nextAssets = [newAsset, ...assets];
    const nextAudit = [{ _id: `l_${randHex(10)}`, action: 'Asset created', performedBy: u.email, details: { assetId }, createdAt }, ...audit];
    saveAll({ assets: nextAssets, audit: nextAudit });
    return newAsset as T;
  }

  if (pathname?.startsWith('/assets/') && method === 'PATCH') {
    const u = requireUser();
    if (u.role === 'citizen') throw new Error('Forbidden');
    const assetKey = decodeURIComponent(pathname.slice('/assets/'.length));
    const body = asJsonBody() as Partial<InfrastructureAsset>;
    const idx = assets.findIndex((a) => a.assetId === assetKey || a._id === assetKey);
    if (idx < 0) throw new Error('Asset not found');
    const prev = assets[idx]!;
    const next: InfrastructureAsset = {
      ...prev,
      condition: (body.condition as InfrastructureAsset['condition']) ?? prev.condition,
      status: (body.status as InfrastructureAsset['status']) ?? prev.status,
      lastMaintenanceDate: body.lastMaintenanceDate ? String(body.lastMaintenanceDate) : body.lastMaintenanceDate === null ? null : prev.lastMaintenanceDate,
      latitude: typeof body.latitude === 'number' ? body.latitude : prev.latitude,
      longitude: typeof body.longitude === 'number' ? body.longitude : prev.longitude,
    };
    const priority = computeAssetPriority(next.condition, next.complaintCount);
    next.priorityLevel = priority.priorityLevel;
    next.priorityScore = priority.priorityScore;
    const nextAssets = assets.slice();
    nextAssets[idx] = next;
    const createdAt = nowIso();
    const nextAudit = [{ _id: `l_${randHex(10)}`, action: 'Asset updated', performedBy: u.email, details: { assetId: prev.assetId }, createdAt }, ...audit];
    saveAll({ assets: nextAssets, audit: nextAudit });
    return next as T;
  }

  if (pathname?.startsWith('/assets/') && method === 'DELETE') {
    const u = requireUser();
    if (u.role === 'citizen') throw new Error('Forbidden');
    const assetKey = decodeURIComponent(pathname.slice('/assets/'.length));
    const toDelete = assets.find((a) => a.assetId === assetKey || a._id === assetKey);
    if (!toDelete) throw new Error('Asset not found');
    const nextAssets = assets.filter((a) => a._id !== toDelete._id);
    const createdAt = nowIso();
    const nextAudit = [{ _id: `l_${randHex(10)}`, action: 'Asset deleted', performedBy: u.email, details: { assetId: toDelete.assetId }, createdAt }, ...audit];
    saveAll({ assets: nextAssets, audit: nextAudit });
    return { message: 'Deleted' } as T;
  }

  // Complaints
  if (pathname === '/complaints' && method === 'GET') {
    const u = requireUser();
    const status = query.get('status') || '';
    const filtered = complaints
      .filter((c) => (u.role === 'citizen' ? c.citizenId === u.id : true))
      .filter((c) => (!status ? true : c.status === status))
      .map((c) => {
        const asset = assets.find((a) => a._id === c.assetId);
        return {
          ...c,
          assetId: asset
            ? { _id: asset._id, assetId: asset.assetId, type: asset.type, location: asset.location, zone: asset.zone, condition: asset.condition, status: asset.status }
            : c.assetId,
        } satisfies Complaint;
      })
      .sort((a, b) => (a.createdAt < b.createdAt ? 1 : -1));
    return filtered as T;
  }

  if (pathname === '/complaints' && method === 'POST') {
    const u = requireUser();
    if (u.role !== 'citizen') throw new Error('Only citizens can raise complaints');
    if (!(options.body instanceof FormData)) throw new Error('Invalid request');
    const form = options.body;
    const assetId = String(pickOne(form, 'assetId') || '');
    const description = String(pickOne(form, 'description') || '').trim();
    if (!assetId) throw new Error('assetId: Invalid value');
    if (!description) throw new Error('description: Invalid value');
    const asset = assets.find((a) => a._id === assetId);
    if (!asset) throw new Error('Asset not found');

    const photos = form.getAll('photos').filter((x): x is File => x instanceof File);
    const photoUrls: string[] = [];
    for (const p of photos.slice(0, 5)) {
      photoUrls.push(await blobToDataUrl(p));
    }
    const voice = pickOne(form, 'voiceNote');
    const voiceNoteUrl = voice instanceof Blob ? await blobToDataUrl(voice) : null;

    const createdAt = nowIso();
    const complaint: StoredComplaint = {
      _id: `c_${randHex(10)}`,
      complaintId: `CMP-${randHex(4).toUpperCase()}`,
      assetId: asset._id,
      citizenId: u.id,
      citizenName: u.fullName,
      description,
      status: 'Pending',
      photos: photoUrls,
      voiceNoteUrl,
      feedback: null,
      createdAt,
    };

    const nextComplaints = [complaint, ...complaints];
    const nextAssets = assets.map((a) => {
      if (a._id !== asset._id) return a;
      const nextCount = (a.complaintCount || 0) + 1;
      const pr = computeAssetPriority(a.condition, nextCount);
      return { ...a, complaintCount: nextCount, priorityLevel: pr.priorityLevel, priorityScore: pr.priorityScore };
    });
    const nextAudit = [{ _id: `l_${randHex(10)}`, action: 'Complaint raised', performedBy: u.email, details: { complaintId: complaint.complaintId }, createdAt }, ...audit];
    saveAll({ complaints: nextComplaints, assets: nextAssets, audit: nextAudit });

    // Return populated like backend
    const populated: Complaint = {
      ...complaint,
      assetId: { _id: asset._id, assetId: asset.assetId, type: asset.type, location: asset.location, zone: asset.zone, condition: asset.condition, status: asset.status },
    };
    return populated as T;
  }

  if (pathname?.match(/^\/complaints\/[^/]+\/status$/) && method === 'PATCH') {
    const u = requireUser();
    if (u.role === 'citizen') throw new Error('Forbidden');
    const id = decodeURIComponent(pathname.split('/')[2] || '');
    const body = asJsonBody() as { status?: ComplaintStatus };
    const status = body.status as ComplaintStatus;
    if (!status) throw new Error('status is required');
    const idx = complaints.findIndex((c) => c._id === id);
    if (idx < 0) throw new Error('Complaint not found');
    const prev = complaints[idx]!;
    const next = { ...prev, status };
    const nextComplaints = complaints.slice();
    nextComplaints[idx] = next;
    const createdAt = nowIso();
    const nextAudit = [{ _id: `l_${randHex(10)}`, action: `Complaint status changed: ${prev.status} → ${status}`, performedBy: u.email, details: { complaintId: prev.complaintId }, createdAt }, ...audit];
    saveAll({ complaints: nextComplaints, audit: nextAudit });
    return next as unknown as T;
  }

  if (pathname?.match(/^\/complaints\/[^/]+\/feedback$/) && method === 'POST') {
    const u = requireUser();
    const id = decodeURIComponent(pathname.split('/')[2] || '');
    const body = asJsonBody() as { rating?: number; comment?: string };
    const idx = complaints.findIndex((c) => c._id === id);
    if (idx < 0) throw new Error('Complaint not found');
    const c = complaints[idx]!;
    if (c.citizenId !== u.id) throw new Error('Forbidden');
    if (c.status !== 'Resolved') throw new Error('Can only give feedback on resolved complaints');
    if (c.feedback?.submittedAt) throw new Error('Feedback already submitted');
    const createdAt = nowIso();
    const next = {
      ...c,
      feedback: {
        rating: Number(body.rating || 5),
        comment: String(body.comment || ''),
        submittedAt: createdAt,
      },
    };
    const nextComplaints = complaints.slice();
    nextComplaints[idx] = next;
    const nextAudit = [{ _id: `l_${randHex(10)}`, action: 'Feedback submitted', performedBy: u.email, details: { complaintId: c.complaintId }, createdAt }, ...audit];
    saveAll({ complaints: nextComplaints, audit: nextAudit });
    return next as unknown as T;
  }

  // Audit + Analytics
  if (pathname === '/audit' && method === 'GET') {
    requireUser();
    const limitStr = query.get('limit');
    const limit = limitStr ? Number(limitStr) : undefined;
    const items = Number.isFinite(limit) ? audit.slice(0, Math.max(0, limit as number)) : audit;
    return items as T;
  }

  if (pathname === '/dashboard/stats' && method === 'GET') {
    requireUser();
    return computeAnalytics(assets, complaints) as T;
  }

  // Admin
  if (pathname === '/admin/officials' && method === 'POST') {
    const u = requireUser();
    if (u.role !== 'superadmin') throw new Error('Forbidden');
    const body = asJsonBody() as { email?: string; password?: string; fullName?: string };
    const email = String(body.email || '').toLowerCase().trim();
    const password = String(body.password || '');
    const fullName = String(body.fullName || '').trim();
    if (!email.includes('@')) throw new Error('email: Invalid value');
    if (password.length < 6) throw new Error('password: Invalid value');
    if (!fullName) throw new Error('fullName: Invalid value');
    if (users.some((x) => x.email.toLowerCase() === email)) throw new Error('Email already registered');
    const createdAt = nowIso();
    const newUser: DemoUser = { id: `u_${randHex(10)}`, email, fullName, role: 'official', password };
    const nextUsers = [newUser, ...users];
    const nextAudit = [{ _id: `l_${randHex(10)}`, action: 'Official account created', performedBy: u.email, details: { email }, createdAt }, ...audit];
    saveAll({ users: nextUsers, audit: nextAudit });
    return { user: { id: newUser.id, email: newUser.email, fullName: newUser.fullName, role: newUser.role } } as T;
  }

  throw new Error(`Demo API: unsupported route ${method} ${pathname}`);
}

async function request<T>(
  path: string,
  options: RequestInit & { skipJson?: boolean } = {}
): Promise<T> {
  if (DEMO_MODE) {
    return await demoRequest<T>(path, options);
  }

  const { skipJson, ...fetchOpts } = options;
  const token = getToken();
  const headers: HeadersInit = {
    ...(options.body instanceof FormData ? {} : { 'Content-Type': 'application/json' }),
    ...(token && { Authorization: `Bearer ${token}` }),
    ...options.headers,
  };
  try {
    const res = await fetch(`${API_BASE}${path}`, { ...fetchOpts, headers });
    const data = skipJson ? null : await res.json().catch(() => ({}));
    if (!res.ok) throw new Error((data as { message?: string })?.message || res.statusText || 'Request failed');
    return (data ?? {}) as T;
  } catch (error) {
    console.error(`API Error on ${path}:`, error);
    throw error;
  }
}

export const api = {
  auth: {
    login: (email: string, password: string) =>
      request<{ token: string; user: { id: string; email: string; fullName: string; role: import('../types/database').Role } }>('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password }),
      }),
    register: (email: string, password: string, fullName: string) =>
      request<{ token: string; user: { id: string; email: string; fullName: string; role: import('../types/database').Role } }>('/auth/register', {
        method: 'POST',
        body: JSON.stringify({ email, password, fullName }),
      }),
    me: () => request<{ id: string; email: string; fullName: string; role: import('../types/database').Role }>('/auth/me'),
  },
  assets: {
    list: (params?: { zone?: string; type?: string }) => {
      const q = new URLSearchParams(params as Record<string, string>).toString();
      return request<import('../types/database').InfrastructureAsset[]>(`/assets${q ? `?${q}` : ''}`);
    },
    get: (assetId: string) =>
      request<import('../types/database').InfrastructureAsset>(`/assets/${encodeURIComponent(assetId)}`),
    create: (body: Record<string, unknown>) =>
      request<import('../types/database').InfrastructureAsset>('/assets', { method: 'POST', body: JSON.stringify(body) }),
    update: (assetId: string, body: Record<string, unknown>) =>
      request<import('../types/database').InfrastructureAsset>(`/assets/${encodeURIComponent(assetId)}`, {
        method: 'PATCH',
        body: JSON.stringify(body),
      }),
    delete: (assetId: string) =>
      request<{ message: string }>(`/assets/${encodeURIComponent(assetId)}`, { method: 'DELETE' }),
  },
  complaints: {
    list: (params?: { status?: string }) => {
      const q = new URLSearchParams(params as Record<string, string>).toString();
      return request<import('../types/database').Complaint[]>(`/complaints${q ? `?${q}` : ''}`);
    },
    get: (id: string) => request<import('../types/database').Complaint>(`/complaints/${id}`),
    create: (formData: FormData) =>
      request<import('../types/database').Complaint>('/complaints', {
        method: 'POST',
        body: formData,
      }),
    updateStatus: (id: string, status: 'Pending' | 'In Progress' | 'Resolved') =>
      request<import('../types/database').Complaint>(`/complaints/${id}/status`, {
        method: 'PATCH',
        body: JSON.stringify({ status }),
      }),
    submitFeedback: (id: string, rating: number, comment?: string) =>
      request<import('../types/database').Complaint>(`/complaints/${id}/feedback`, {
        method: 'POST',
        body: JSON.stringify({ rating, comment: comment || '' }),
      }),
  },
  audit: {
    list: (limit?: number) =>
      request<import('../types/database').AuditLog[]>(`/audit${limit ? `?limit=${limit}` : ''}`),
  },
  analytics: {
    // New centralized dashboard stats endpoint
    dashboard: () => request<import('../types/database').DashboardAnalytics>('/dashboard/stats'),
  },
  admin: {
    createOfficial: (email: string, password: string, fullName: string) =>
      request<{ user: { id: string; email: string; fullName: string; role: import('../types/database').Role } }>('/admin/officials', {
        method: 'POST',
        body: JSON.stringify({ email, password, fullName }),
      }),
  },
  chat: (messages: { role: string; content: string }[]) =>
    request<{ reply: string }>('/chat', {
      method: 'POST',
      body: JSON.stringify({ messages }),
    }),
};
