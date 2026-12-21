import { useState } from 'react';
import { changePassword } from '../services/api';

export default function ChangePassword() {
    const [current, setCurrent] = useState('');
    const [next, setNext] = useState('');
    const [message, setMessage] = useState('');

    const submit = async (e) => {
        e.preventDefault();
        setMessage('');
        try {
            await changePassword(current, next);
            setCurrent('');
            setNext('');
            setMessage('Password changed.');
        } catch (err) {
            setMessage(err.response?.data?.error || 'Could not change the password.');
        }
    };

    return (
        <form onSubmit={submit} className="panel max-w-md space-y-3 p-5">
            <h2 className="text-lg font-semibold">Change password</h2>
            <input type="password" required autoComplete="current-password" placeholder="Current password" className="input-field" value={current} onChange={(e) => setCurrent(e.target.value)} />
            <input type="password" required minLength={8} autoComplete="new-password" placeholder="New password (8+ characters)" className="input-field" value={next} onChange={(e) => setNext(e.target.value)} />
            <button className="btn-primary">Change password</button>
            <p role="status" className="text-sm">{message}</p>
        </form>
    );
}
