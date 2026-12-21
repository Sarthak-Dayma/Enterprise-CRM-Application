/** @type {import('tailwindcss').Config} */
export default {
    content: [
        "./index.html",
        "./src/**/*.{js,ts,jsx,tsx}",
    ],
    darkMode: 'class',
    theme: {
        extend: {
            colors: {
                gray: { 50: '#f5f8f7', 100: '#eaefee', 200: '#dbe3e1', 300: '#c1cdca', 400: '#8c9e9a', 500: '#627571', 600: '#475955', 700: '#35443f', 800: '#22302d', 900: '#16211f', 950: '#0b1312' },
                blue: { 50: '#effaf8', 100: '#d7f1ed', 200: '#b0e2dc', 300: '#7ccdc5', 400: '#46afa8', 500: '#27938e', 600: '#0f766e', 700: '#115e59', 800: '#134b48', 900: '#133f3d', 950: '#062524' },
                indigo: { 50: '#effaf8', 100: '#d7f1ed', 200: '#b0e2dc', 300: '#7ccdc5', 400: '#46afa8', 500: '#27938e', 600: '#0f766e', 700: '#115e59', 800: '#134b48', 900: '#133f3d', 950: '#062524' },
                ink: '#0c2b29',
                primary: '#0f766e',
                secondary: '#35443f',
                success: '#15803d',
                warning: '#b45309',
                danger: '#b91c1c',
                dark: '#0b1312',
                card: '#16211f',
                light: '#f5f8f7',
            },
            borderRadius: { lg: '0.375rem', xl: '0.5rem', '2xl': '0.625rem', '3xl': '0.75rem' },
            boxShadow: { sm: 'none', DEFAULT: '0 1px 2px rgb(12 43 41 / 0.08)', lg: '0 4px 12px rgb(12 43 41 / 0.10)', xl: '0 8px 24px rgb(12 43 41 / 0.14)' },
            fontFamily: {
                sans: [
                    'Schibsted Grotesk',
                    "-apple-system",
                    "BlinkMacSystemFont",
                    "Segoe UI",
                    "Roboto",
                    "Helvetica Neue",
                    "Arial",
                    "sans-serif",
                ],
            },
            backdropBlur: {
                xs: '2px',
            },
            animation: {
                marquee: 'marquee 25s linear infinite',
            },
            keyframes: {
                marquee: {
                    '0%': { transform: 'translateX(0%)' },
                    '100%': { transform: 'translateX(-100%)' },
                }
            }
        },
    },
    plugins: [],
}
