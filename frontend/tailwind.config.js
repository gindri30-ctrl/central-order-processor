/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        ink: '#1f2933',
        river: '#2563eb',
        mint: '#0f766e',
        paper: '#f8fafc'
      }
    }
  },
  plugins: []
};

