import '@testing-library/jest-dom'

// Mock matchMedia
Object.defineProperty(window, 'matchMedia', {
  writable: true,
  value: jest.fn().mockImplementation(query => ({
    matches: false,
    media: query,
    onchange: null,
    addListener: jest.fn(),
    removeListener: jest.fn(),
    addEventListener: jest.fn(),
    removeEventListener: jest.fn(),
    dispatchEvent: jest.fn(),
  })),
})

// Mock audio API
Object.defineProperty(window.navigator, 'mediaDevices', {
  writable: true,
  value: {
    getUserMedia: jest.fn().mockImplementation(() => Promise.resolve({})),
  },
})

Object.defineProperty(window, 'AudioContext', {
  writable: true,
  value: jest.fn().mockImplementation(() => ({
    createMediaStreamSource: jest.fn().mockReturnValue({
      connect: jest.fn(),
    }),
    audioWorklet: {
      addModule: jest.fn().mockResolvedValue(undefined),
    },
    close: jest.fn().mockResolvedValue(undefined),
  })),
})

Object.defineProperty(window, 'AudioWorkletNode', {
  writable: true,
  value: jest.fn().mockImplementation(() => ({
    port: {
      onmessage: null,
      postMessage: jest.fn(),
    },
    connect: jest.fn(),
    disconnect: jest.fn(),
  })),
})