import { registerWebModule, NativeModule } from 'expo';

import { RnSuperPdfModuleEvents } from './RnSuperPdf.types';

class RnSuperPdfModule extends NativeModule<RnSuperPdfModuleEvents> {
  PI = Math.PI;
  async setValueAsync(value: string): Promise<void> {
    this.emit('onChange', { value });
  }
  hello() {
    return 'Hello world! 👋';
  }
}

export default registerWebModule(RnSuperPdfModule, 'RnSuperPdfModule');
