export const pcmWorkletCode = `
class PcmProcessor extends AudioWorkletProcessor {
  constructor() {
    super();
    this._bufferSize = 1024;
    this._buffer = new Int16Array(this._bufferSize);
    this._bufferIdx = 0;
  }

  process(inputs, outputs, parameters) {
    const input = inputs[0];
    if (!input || !input[0]) return true;

    const channel = input[0];
    for (let i = 0; i < channel.length; i++) {
      // Float32 to Int16
      let sample = Math.max(-1, Math.min(1, channel[i]));
      this._buffer[this._bufferIdx++] = sample < 0 ? sample * 0x8000 : sample * 0x7FFF;

      if (this._bufferIdx >= this._bufferSize) {
        this.port.postMessage(this._buffer);
        this._buffer = new Int16Array(this._bufferSize);
        this._bufferIdx = 0;
      }
    }

    return true;
  }
}

registerProcessor('pcm-processor', PcmProcessor);
`;