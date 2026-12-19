/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        obsidian: '#090B10',
        surface: '#131722',
        'surface-elevated': '#1B2030',
        coral: '#FF4D67',
        'coral-container': '#3E1621',
        mint: '#00E5C3',
        'mint-container': '#0B3530',
        amber: '#FFB020',
        verified: '#10B981',
        'verified-bg': '#0D3327',
        'external-gray': '#94A3B8',
        'external-bg': '#232938',
        'text-primary': '#F8FAFC',
        'text-secondary': '#94A3B8',
      },
      fontFamily: {
        sans: ['Cairo', 'Inter', 'system-ui', 'sans-serif'],
      },
    },
  },
  plugins: [],
};
