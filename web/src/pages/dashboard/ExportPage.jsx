import { useState } from 'react';
import { Download } from 'lucide-react';
import { getAllLeads, getAllCustomers, getAllDeals, getAllTickets } from '../../services/api';

const SOURCES = { Leads: getAllLeads, Customers: getAllCustomers, Deals: getAllDeals, Tickets: getAllTickets };

const cell = (v) => {
    let text = v == null ? '' : typeof v === 'object' ? JSON.stringify(v) : String(v);
    // Stops spreadsheet apps treating user input as a formula.
    if (/^[=+\-@]/.test(text)) text = `'${text}`;
    return `"${text.replace(/"/g, '""')}"`;
};

export default function ExportPage() {
    const [message, setMessage] = useState('');

    const download = async (name) => {
        setMessage('');
        try {
            const rows = await SOURCES[name]();
            if (!rows.length) return setMessage(`There are no ${name.toLowerCase()} to export.`);
            const keys = Object.keys(rows[0]).filter((k) => k !== 'companyId');
            const csv = [keys.map(cell).join(','), ...rows.map((r) => keys.map((k) => cell(r[k])).join(','))].join('\r\n');
            const url = URL.createObjectURL(new Blob(['\ufeff', csv], { type: 'text/csv;charset=utf-8' }));
            const link = Object.assign(document.createElement('a'), { href: url, download: `${name.toLowerCase()}.csv` });
            link.click();
            URL.revokeObjectURL(url);
            setMessage(`Exported ${rows.length} ${name.toLowerCase()}.`);
        } catch {
            setMessage(`Could not export ${name.toLowerCase()}. Check that its service is running.`);
        }
    };

    return (
        <div className="max-w-xl space-y-6">
            <h1 className="text-2xl font-semibold">Export data</h1>
            <ul className="panel divide-y divide-gray-200 dark:divide-gray-700">
                {Object.keys(SOURCES).map((name) => (
                    <li key={name} className="flex items-center justify-between p-4">
                        <span className="font-medium">{name}</span>
                        <button className="btn-primary inline-flex items-center gap-2" onClick={() => download(name)}>
                            <Download size={16} /> Download CSV
                        </button>
                    </li>
                ))}
            </ul>
            <p role="status" className="text-sm text-gray-600 dark:text-gray-400">{message}</p>
        </div>
    );
}
