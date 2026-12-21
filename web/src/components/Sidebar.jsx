import { NavLink } from 'react-router-dom';
import {
    LayoutDashboard, Users, UserPlus, FileText, BarChart2, Settings, HelpCircle, Megaphone,
    Headphones, Calendar, GitBranch, Puzzle, Clock, TrendingUp, Download,
} from 'lucide-react';

const GROUPS = [
    ['Sell', [['', 'Overview', LayoutDashboard], ['leads', 'Leads', UserPlus], ['deals', 'Deals', FileText], ['followups', 'Follow-ups', Clock], ['forecast', 'Forecast', TrendingUp]]],
    ['Serve', [['customers', 'Customers', Users], ['activities', 'Activities', Calendar], ['tickets', 'Tickets', Headphones], ['marketing', 'Marketing', Megaphone]]],
    ['Manage', [['analytics', 'Analytics', BarChart2], ['team', 'Team', Users], ['workflows', 'Workflows', GitBranch], ['integrations', 'Integrations', Puzzle], ['export', 'Export', Download], ['settings', 'Settings', Settings], ['help', 'Help', HelpCircle]]],
];

export default function Sidebar() {
    return (
        <aside className="w-56 fixed inset-y-0 left-0 z-50 hidden lg:flex flex-col bg-ink text-teal-50">
            <div className="h-16 flex items-center px-5 text-xl font-bold">UniQ CRM</div>
            <nav className="flex-1 overflow-y-auto pb-6">
                {GROUPS.map(([title, links]) => (
                    <div key={title} className="mt-4">
                        <p className="px-5 pb-1 text-sm text-teal-200/60">{title}</p>
                        {links.map(([path, label, Icon]) => (
                            <NavLink
                                key={label}
                                to={path ? `/dashboard/${path}` : '/dashboard'}
                                end={!path}
                                className={({ isActive }) =>
                                    `flex items-center gap-3 border-l-4 px-4 py-2 text-sm ${isActive
                                        ? 'border-teal-300 bg-white/10 font-semibold text-white'
                                        : 'border-transparent text-teal-100/80 hover:bg-white/5 hover:text-white'}`
                                }
                            >
                                <Icon size={17} /> {label}
                            </NavLink>
                        ))}
                    </div>
                ))}
            </nav>
        </aside>
    );
}
