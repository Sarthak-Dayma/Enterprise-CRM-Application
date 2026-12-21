import { useEffect, useState } from 'react';
import { getAllDeals } from '../../services/api';

const money = (n) => new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(n);
// Used when a deal has no probability of its own.
const STAGE_ODDS = { NEW: 10, QUALIFIED: 25, PROPOSAL: 50, NEGOTIATION: 75 };

export default function ForecastPage() {
    const [deals, setDeals] = useState(null);
    const [error, setError] = useState(false);

    useEffect(() => {
        getAllDeals().then(setDeals).catch(() => { setError(true); setDeals([]); });
    }, []);

    if (deals === null) return <p className="text-gray-500">Loading…</p>;

    const open = deals.filter((d) => d.stage in STAGE_ODDS);
    const rows = {};
    for (const deal of open) {
        const month = deal.expectedCloseDate?.slice(0, 7) || 'No close date';
        const value = Number(deal.value) || 0;
        rows[month] ??= { count: 0, total: 0, weighted: 0 };
        rows[month].count += 1;
        rows[month].total += value;
        rows[month].weighted += value * (deal.probability ?? STAGE_ODDS[deal.stage]) / 100;
    }
    const months = Object.keys(rows).sort();
    const max = Math.max(1, ...months.map((m) => rows[m].total));

    return (
        <div className="max-w-4xl space-y-6">
            <h1 className="text-2xl font-semibold">Forecast</h1>
            {error && <p role="alert" className="text-sm text-red-600">Could not load deals.</p>}
            <p className="text-gray-600 dark:text-gray-400">
                Open deals by expected close month. The solid bar is the value weighted by each deal’s probability.
            </p>
            {months.length === 0 ? <p className="text-gray-500">No open deals yet.</p> : (
                <ul className="panel divide-y divide-gray-200 dark:divide-gray-700">
                    {months.map((m) => (
                        <li key={m} className="p-4 space-y-2">
                            <div className="flex flex-wrap justify-between gap-2">
                                <span className="font-medium">{m} <span className="text-gray-500 font-normal">({rows[m].count} deals)</span></span>
                                <span className="tabular-nums">{money(rows[m].weighted)} of {money(rows[m].total)}</span>
                            </div>
                            <div className="h-3 rounded-sm bg-primary/20" style={{ width: `${(rows[m].total / max) * 100}%` }}>
                                <div className="h-full rounded-sm bg-primary" style={{ width: `${rows[m].total ? (rows[m].weighted / rows[m].total) * 100 : 0}%` }} />
                            </div>
                        </li>
                    ))}
                </ul>
            )}
        </div>
    );
}
