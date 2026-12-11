/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        navy: {
          950: '#050814',
          900: '#0a1026',
          800: '#111a3a',
          700: '#1a2652',
        }
      }
    },
  },
  plugins: [],
}
