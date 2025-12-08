module.exports = {
  // Use react-scripts preset
  preset: 'react-scripts',
  
  // Include packages directory in test paths
  testMatch: [
    '<rootDir>/src/**/__tests__/**/*.{js,jsx,ts,tsx}',
    '<rootDir>/src/**/*.{spec,test}.{js,jsx,ts,tsx}',
    '<rootDir>/packages/**/__tests__/**/*.{js,jsx,ts,tsx}',
    '<rootDir>/packages/**/*.{spec,test}.{js,jsx,ts,tsx}',
  ],
  
  // Module name mapper for package imports
  moduleNameMapper: {
    '^@ui-components/(.*)$': '<rootDir>/packages/ui-components/src/$1',
    '^@api-client/(.*)$': '<rootDir>/packages/api-client/src/$1',
    '^@shared-types/(.*)$': '<rootDir>/packages/shared-types/src/$1',
    '^@utils/(.*)$': '<rootDir>/packages/utils/src/$1',
  },
  
  // Setup files
  setupFilesAfterEnv: ['<rootDir>/src/setupTests.ts'],
  
  // Coverage configuration
  collectCoverageFrom: [
    'src/**/*.{js,jsx,ts,tsx}',
    'packages/**/*.{js,jsx,ts,tsx}',
    '!src/**/*.d.ts',
    '!src/index.tsx',
    '!src/reportWebVitals.ts',
    '!packages/**/index.{js,ts}',
  ],
};
