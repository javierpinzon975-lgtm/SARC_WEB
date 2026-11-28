import { useApp } from './context/AppContext';
import Header from './components/Header';
import AuthSection from './components/AuthSection';
import Panel_Paciente from './components/Panel_Paciente';
import Panel_Recepcionista from './components/Panel_Recepcionista';
import Panel_Medico from './components/Panel_Medico';
import WelcomeOverlay from './components/WelcomeOverlay';

export default function App() {
    const { currentUser } = useApp();

    return (
        <>
            <div className={`background-overlay${currentUser ? ' background-overlay--panels' : ''}`}></div>
            <Header />
            <WelcomeOverlay />

            <div className="main-container">
                {!currentUser && <AuthSection />}
                {currentUser && currentUser.tipo === 'paciente' && <Panel_Paciente />}
                {currentUser && currentUser.tipo === 'recepcionista' && <Panel_Recepcionista />}
                {currentUser && currentUser.tipo === 'medico' && <Panel_Medico />}
            </div>
        </>
    );
}
