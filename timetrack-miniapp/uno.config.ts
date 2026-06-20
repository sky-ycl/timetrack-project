import { defineConfig, presetUno } from 'unocss'
import { presetUni } from '@uni-helper/unocss-preset-uni'

export default defineConfig({
  presets: [presetUno(), presetUni()],
  theme: {
    colors: {
      primary: '#126d27',
      'primary-container': '#66bb6a',
      'active-green': '#66BB6A',
      secondary: '#006688',
      'secondary-container': '#58cafe',
      tertiary: '#9d3b63',
      'tertiary-container': '#f884ae',
      'tertiary-fixed': '#ffd9e3',
      'soft-mint': '#E8F5E9',
      'pale-azure': '#E1F5FE',
      'milk-white': '#FAF9F6',
      surface: '#faf9f6',
      'surface-lowest': '#ffffff',
      'surface-container': '#efeeeb',
      'surface-container-high': '#e9e8e5',
      'surface-variant': '#e3e2e0',
      'text-main': '#1a1c1a',
      'text-muted': '#7F8C8D',
      'outline-variant': '#bfcaba',
      error: '#ba1a1a',
      'error-container': '#ffdad6',
      'primary-fixed-dim': '#83da85',
    },
    borderRadius: {
      DEFAULT: '1rem',
      lg: '2rem',
      xl: '3rem',
      full: '9999px',
    },
    fontSize: {
      'display-lg': ['28px', { lineHeight: '36px', fontWeight: '700' }],
      'headline-md': ['24px', { lineHeight: '32px', fontWeight: '600' }],
      'title-lg': ['20px', { lineHeight: '28px', fontWeight: '600' }],
      'body-lg': ['16px', { lineHeight: '24px', fontWeight: '400' }],
      'body-md': ['14px', { lineHeight: '22px', fontWeight: '400' }],
      'label-sm': ['12px', { lineHeight: '16px', fontWeight: '500' }],
    },
  },
  shortcuts: {
    'card': 'bg-surface-lowest rounded-DEFAULT shadow-[0_8px_30px_rgba(0,0,0,0.04)]',
    'nav-glass': 'bg-[rgba(250,249,246,0.85)]',
    'btn-primary': 'bg-gradient-to-r from-active-green to-primary-container text-white rounded-full text-title-lg shadow-[0_4px_15px_rgba(102,187,106,0.3)]',
    'btn-fab': 'bg-gradient-to-tr from-active-green to-primary-container text-white rounded-full shadow-lg',
    'tag-chip': 'px-sm py-xs rounded-full text-label-sm',
    'input-field': 'bg-surface rounded-DEFAULT border border-outline-variant/40 py-sm px-md text-body-lg',
  },
})
