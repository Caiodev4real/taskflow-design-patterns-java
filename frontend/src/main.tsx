import React from 'react';
import {createRoot} from 'react-dom/client';
import './styles.css';
import AuthGate from './AuthGate.tsx';
createRoot(document.getElementById('root')!).render(<React.StrictMode><AuthGate/></React.StrictMode>);
