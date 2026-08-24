/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      animation: {
        'ios-fade-in': 'ios-fade-in 0.5s cubic-bezier(0.22, 1, 0.36, 1) both',
        'ios-slide-up': 'ios-slide-up 0.4s cubic-bezier(0.34, 1.56, 0.64, 1) both',
        'ios-bounce-in': 'ios-bounce-in 0.5s cubic-bezier(0.34, 1.56, 0.64, 1) both',
        'ios-scale-in': 'ios-scale-in 0.3s cubic-bezier(0.22, 1, 0.36, 1) both',
      },
      transitionTimingFunction: {
        'spring': 'cubic-bezier(0.22, 1, 0.36, 1)',
        'spring-bounce': 'cubic-bezier(0.34, 1.56, 0.64, 1)',
      },
      backdropBlur: {
        'ios': '24px',
        'ios-heavy': '40px',
      },
      borderRadius: {
        'ios': '16px',
        'ios-lg': '20px',
      },
    },
  },
  plugins: [],
};
