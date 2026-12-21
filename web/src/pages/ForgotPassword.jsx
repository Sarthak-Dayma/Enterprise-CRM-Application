import { Link } from 'react-router-dom';
import Navbar from '../components/Navbar';

export default function ForgotPassword() {
    return (
        <div className="min-h-screen flex flex-col">
            <Navbar />
            <main className="flex-grow flex items-center justify-center px-4 pt-24">
                <div className="panel max-w-md space-y-4 p-6">
                    <h1 className="text-xl font-semibold">Password reset by email isn’t available yet</h1>
                    <p className="text-gray-600 dark:text-gray-400">Ask your company administrator for help. If you’re still signed in somewhere, you can change your password in Settings.</p>
                    <Link to="/login" className="btn-primary inline-block">Back to sign in</Link>
                </div>
            </main>
        </div>
    );
}
