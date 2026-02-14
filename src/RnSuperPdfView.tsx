import { requireNativeView } from 'expo';
import * as React from 'react';

import { RnSuperPdfViewProps } from './RnSuperPdf.types';

const NativeView: React.ComponentType<RnSuperPdfViewProps> =
  requireNativeView('RnSuperPdf');

export default function RnSuperPdfView(props: RnSuperPdfViewProps) {
  return <NativeView {...props} />;
}
