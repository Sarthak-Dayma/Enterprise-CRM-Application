import { useEffect, useState } from 'react';
import { Check, Trash2 } from 'lucide-react';
import { getPendingFollowups, createFollowup, completeFollowup, deleteFollowup, getAllDeals, getUser } from '../../services/api';

const TYPES = ['CALL', 'EMAIL', 'MEETING', 'DEMO', 'OTHER'];
const EMPTY = { dealId: '', type: 'CALL', scheduledAt: '', notes: '' };

export default function FollowupsPage() {
    const [items, setItems] = useState(null);
    const [deals, setDeals] = useState([]);
    const [form, setForm] = useState(EMPTY);
    const [error, setError] = useState('');

    const load = () =>
        getPendingFollowups()
            .then((list) => setItems(list.sort((a, b) => String(a.scheduledAt).localeCompare(String(b.scheduledAt)))))
            .catch(() => { setItems([]); setError('Could not load follow-ups. Check that the sales service is running.'); });

    useEffect(() => {
        load();
        getAllDeals().then(setDeals).catch(() => {});
    }, []);

    const run = async (action) => {
        setError('');
        try { await action(); await load(); } catch { setError('That did not save. Try again.'); }
    };

    const submit = (e) => {
        e.preventDefault();
        run(async () => {
            await createFollowup({ ...form, dealId: form.dealId ? Number(form.dealId) : null, assignedTo: getUser()?.id });
            setForm(EMPTY);
        });
    };

    const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });
    const dealTitle = (id) => deals.find((d) => d.id === id)?.title;

    return (
        <div className="max-w-4xl space-y-6">
            <h1 className="text-2xl font-semibold">Follow-ups</h1>
            {error && <p role="alert" className="text-sm text-red-600">{error}</p>}

            <form onSubmit={submit} className="panel grid gap-3 p-4 sm:grid-cols-3">
                <select aria-label="Type" className="input-field" value={form.type} onChange={set('type')}>
                    {TYPES.map((t) => <option key={t} value={t}>{t[0] + t.slice(1).toLowerCase()}</option>)}
                </select>
                <input aria-label="When" type="datetime-local" required className="input-field" value={form.scheduledAt} onChange={set('scheduledAt')} />
                <select aria-label="Deal" className="input-field" value={form.dealId} onChange={set('dealId')}>
                    <option value="">No deal</option>
                    {deals.map((d) => <option key={d.id} value={d.id}>{d.title}</option>)}
                </select>
                <input aria-label="Notes" required maxLength={500} placeholder="What needs to happen?" className="input-field sm:col-span-2" value={form.notes} onChange={set('notes')} />
                <button className="btn-primary">Add follow-up</button>
            </form>

            {items === null ? <p className="text-gray-500">Loading…</p>
                : items.length === 0 ? <p className="text-gray-500">Nothing pending. Add your next call or meeting above.</p>
                : (
                    <ul className="panel divide-y divide-gray-200 dark:divide-gray-700">
                        {items.map((f) => {
                            const late = f.scheduledAt && new Date(f.scheduledAt) < new Date();
                            return (
                                <li key={f.id} className="flex items-center gap-4 p-4">
                                    <div className="min-w-0 flex-1">
                                        <p className="font-medium break-words">{f.notes}</p>
                                        <p className={`text-sm ${late ? 'text-red-600' : 'text-gray-500'}`}>
                                            {f.type?.toLowerCase()}, {f.scheduledAt ? new Date(f.scheduledAt).toLocaleString() : 'no date'}
                                            {late ? ' (overdue)' : ''}{dealTitle(f.dealId) ? `, ${dealTitle(f.dealId)}` : ''}
                                        </p>
                                    </div>
                                    <button aria-label="Mark done" title="Mark done" className="p-2 text-primary" onClick={() => run(() => completeFollowup(f.id))}><Check size={18} /></button>
                                    <button aria-label="Delete" title="Delete" className="p-2 text-gray-400 hover:text-red-600" onClick={() => run(() => deleteFollowup(f.id))}><Trash2 size={18} /></button>
                                </li>
                            );
                        })}
                    </ul>
                )}
        </div>
    );
}
