import { useApp } from '../context/AppContext';

export default function WelcomeOverlay() {
    const { welcomeName, currentUser } = useApp();
    const visible = Boolean(welcomeName);

    const rol = currentUser && currentUser.tipo
        ? currentUser.tipo.charAt(0).toUpperCase() + currentUser.tipo.slice(1)
        : '';

    if (!visible) return null;

    return (
        <div id="welcome-overlay" className="welcome-overlay" aria-live="polite" aria-atomic="true">
            <div className="welcome-card" role="status">
                <div className="welcome-logo">
                    <span className="welcome-logo-ring" aria-hidden="true"></span>
                    <img src="/img/Logo_Sistema.png" alt="Logo SARC" />
                </div>
                <p className="welcome-eyebrow">SARC · SISTEMA DE SALUD</p>
                <h2>¡Bienvenido(a) al sistema!</h2>
                <p className="welcome-name">{welcomeName}</p>
                <p>{rol}</p>
            </div>
        </div>
    );
}
