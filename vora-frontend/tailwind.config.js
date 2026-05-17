/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        aura: '#0070F3',
        dark: '#050505',
        light: '#F5F5F5'
      }
    },
  },
  plugins: [],
}