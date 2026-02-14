import * as React from 'react';

import { RnSuperPdfViewProps } from './RnSuperPdf.types';

export default function RnSuperPdfView(props: RnSuperPdfViewProps) {
  return (
    <div>
      <iframe
        style={{ flex: 1 }}
        src={props.url}
        onLoad={() => props.onLoad({ nativeEvent: { url: props.url } })}
      />
    </div>
  );
}
