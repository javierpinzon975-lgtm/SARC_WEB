import { useState } from 'react';
import {
    actualizarPasswordPersonal,
    listarPersonalAdministrativo
} from '../services/api';

export default function AdminPasswordPanel() {
    const [adminPassword, setAdminPassword] = useState('');
    const [personal, setPersonal] = useState(null);
    const [passwords, setPasswords] = useState({});
    const [confirmations, setConfirmations] = useState({});
    const [loading, setLoading] = useState(false);
    const [updatingId, setUpdatingId] = useState(null);
    const [error, setError] = useState('');
    const [notice, setNotice] = useState('');

    async function cargarPersonal(event) {
        event.preventDefault();
        setLoading(true);
        setError('');
        setNotice('');
        try {
            const cuentas = await listarPersonalAdministrativo(adminPassword);
            setPersonal(cuentas);
        } catch (requestError) {
            setError(requestError.message);
        } finally {
            setLoading(false);
        }
    }

    async function guardarPassword(event, cuenta) {
        event.preventDefault();
        const password = passwords[cuenta.id] || '';
        if (password.length < 8 || password.length > 72) {
            setError('La contraseña debe tener entre 8 y 72 caracteres.');
            return;
        }
        if (password !== (confirmations[cuenta.id] || '')) {
            setError('Las contraseñas no coinciden.');
            return;
        }

        setUpdatingId(cuenta.id);
        setError('');
        setNotice('');
        try {
            await actualizarPasswordPersonal(cuenta.id, password, adminPassword);
            setPasswords(current => ({ ...current, [cuenta.id]: '' }));
            setConfirmations(current => ({ ...current, [cuenta.id]: '' }));
            setNotice(`Contraseña actualizada para ${cuenta.nombre}.`);
        } catch (requestError) {
            setError(requestError.message);
        } finally {
            setUpdatingId(null);
        }
    }

    function cerrarSesionAdministrativa() {
        setAdminPassword('');
        setPersonal(null);
        setPasswords({});
        setConfirmations({});
        setError('');
        setNotice('');
    }

    return (
        <section className="admin-password-panel" aria-labelledby="admin-password-title">
            <h3 id="admin-password-title">Administrar personal</h3>
            <p className="admin-panel-description">
                Consulta las cuentas de médicos y recepción y establece una contraseña individual para cada persona.
            </p>

            {personal === null ? (
                <form className="admin-access-form" onSubmit={cargarPersonal}>
                    <div className="form-group">
                        <label htmlFor="admin-password">Clave administrativa</label>
                        <input
                            id="admin-password"
                            type="password"
                            autoComplete="current-password"
                            required
                            value={adminPassword}
                            onChange={event => setAdminPassword(event.target.value)}
                        />
                    </div>
                    <button className="btn-primary" type="submit" disabled={loading}>
                        {loading ? 'Verificando…' : 'Acceder al panel'}
                    </button>
                </form>
            ) : (
                <>
                    <div className="admin-panel-toolbar">
                        <span>{personal.length} cuentas de personal</span>
                        <button className="btn-secondary btn-small" type="button" onClick={cerrarSesionAdministrativa}>
                            Cerrar panel
                        </button>
                    </div>
                    <div className="admin-staff-list">
                        {personal.map(cuenta => (
                            <form
                                className="admin-staff-card"
                                key={cuenta.id}
                                onSubmit={event => guardarPassword(event, cuenta)}
                            >
                                <div className="admin-staff-heading">
                                    <div>
                                        <strong>{cuenta.nombre}</strong>
                                        <span>{cuenta.tipo === 'MEDICO' ? 'Médico' : 'Recepcionista'}</span>
                                    </div>
                                    <span className="admin-staff-id">ID: {cuenta.identificacion}</span>
                                </div>
                                {cuenta.especialidad && (
                                    <p className="admin-staff-specialty">{cuenta.especialidad}</p>
                                )}
                                <div className="admin-password-fields">
                                    <div className="form-group">
                                        <label htmlFor={`staff-password-${cuenta.id}`}>Nueva contraseña</label>
                                        <input
                                            id={`staff-password-${cuenta.id}`}
                                            type="password"
                                            autoComplete="new-password"
                                            minLength="8"
                                            maxLength="72"
                                            required
                                            value={passwords[cuenta.id] || ''}
                                            onChange={event => setPasswords(current => ({
                                                ...current,
                                                [cuenta.id]: event.target.value
                                            }))}
                                        />
                                    </div>
                                    <div className="form-group">
                                        <label htmlFor={`staff-confirm-${cuenta.id}`}>Confirmar contraseña</label>
                                        <input
                                            id={`staff-confirm-${cuenta.id}`}
                                            type="password"
                                            autoComplete="new-password"
                                            minLength="8"
                                            maxLength="72"
                                            required
                                            value={confirmations[cuenta.id] || ''}
                                            onChange={event => setConfirmations(current => ({
                                                ...current,
                                                [cuenta.id]: event.target.value
                                            }))}
                                        />
                                    </div>
                                </div>
                                <button
                                    className="btn-primary"
                                    type="submit"
                                    disabled={updatingId !== null}
                                >
                                    {updatingId === cuenta.id ? 'Guardando…' : 'Guardar contraseña'}
                                </button>
                            </form>
                        ))}
                    </div>
                </>
            )}

            {error && <p className="admin-feedback error" role="alert">{error}</p>}
            {notice && <p className="admin-feedback success" role="status">{notice}</p>}
        </section>
    );
}
