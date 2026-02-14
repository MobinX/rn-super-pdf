import React from 'react';
import { requireNativeView } from 'expo';
import { PageProps } from './RnSuperPdf.types';

// Import native Page view - note we need to specify which view to use
// Since we have multiple views in the module, we need a different approach
// For now, we'll create this as a placeholder
const NativePageView = requireNativeView('RnSuperPdfPage');

const Page: React.FC<PageProps> = (props) => {
  const { index, overlayHighlightedText = [], style } = props;

  return (
    <NativePageView
      index={index}
      overlayHighlightedText={overlayHighlightedText}
      style={style}
    />
  );
};

Page.displayName = 'Page';

export default Page;
