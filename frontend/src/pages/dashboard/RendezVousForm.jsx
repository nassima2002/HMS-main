import React, { useState } from 'react';
import {
    Calendar, Clock, User, Stethoscope, FileText, Loader,
    CheckCircle, AlertCircle, X
} from 'lucide-react';

const RENDEZVOUS_API_URL = 'http://localhost:8083/api/rendezvous';

export default function RendezVousForm({ patients, medecins, onCreated, onCancel }) {
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [success, setSuccess] = useState(null);

    const [formData, setFormData] = useState({
        patientId: '',
        medecinId: '',
        dateRendezVous: '',
        heureRdv: '',
        motif: '',
        typeRendezVous: 'CONSULTATION',
        status: 'PLANIFIE',
        notes: ''
    });

    // ✅ Logs pour debug - À RETIRER EN PRODUCTION
    console.log('🔍 RendezVousForm - Patients reçus:', patients);
    console.log('🔍 RendezVousForm - Médecins reçus:', medecins);

    const getAuthToken = () =>
        localStorage.getItem('token') ||
        localStorage.getItem('authToken') ||
        sessionStorage.getItem('authToken') ||
        '';

    const getHeaders = () => {
        const token = getAuthToken();
        const h = { 'Content-Type': 'application/json' };
        if (token) h['Authorization'] = `Bearer ${token}`;
        return h;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        // ✅ VALIDATION STRICTE AVANT ENVOI
        if (!formData.patientId || !formData.medecinId || !formData.dateRendezVous || !formData.heureRdv) {
            setError('Veuillez remplir tous les champs obligatoires (Patient, Médecin, Date, Heure)');
            setTimeout(() => setError(null), 5000);
            return;
        }

        // ✅ Vérifier que les IDs sont bien des nombres
        const patientIdNum = parseInt(formData.patientId);
        const medecinIdNum = parseInt(formData.medecinId);

        if (isNaN(patientIdNum) || isNaN(medecinIdNum)) {
            setError('IDs Patient ou Médecin invalides. Veuillez réessayer.');
            setTimeout(() => setError(null), 5000);
            return;
        }

        // ✅ Vérifier que la date n'est pas dans le passé
        const selectedDate = new Date(formData.dateRendezVous);
        const today = new Date();
        today.setHours(0, 0, 0, 0);

        if (selectedDate < today) {
            setError('La date du rendez-vous ne peut pas être dans le passé');
            setTimeout(() => setError(null), 5000);
            return;
        }

        setLoading(true);
        setError(null);

        try {
            // ✅ PAYLOAD ADAPTÉ AU BACKEND (idPatient/idMedecin)
            const payload = {
                idPatient: patientIdNum,  // ✅ Backend attend "idPatient"
                idMedecin: medecinIdNum,  // ✅ Backend attend "idMedecin"
                dateRendezVous: formData.dateRendezVous,
                heureRdv: formData.heureRdv,
                motif: formData.motif?.trim() || 'Consultation',
                typeRendezVous: formData.typeRendezVous,
                status: formData.status,
                notes: formData.notes?.trim() || null
            };

            console.log('📤 Payload envoyé au backend:', payload);
            console.log('🌐 URL:', RENDEZVOUS_API_URL);

            const res = await fetch(RENDEZVOUS_API_URL, {
                method: 'POST',
                headers: getHeaders(),
                body: JSON.stringify(payload)
            });

            console.log('📥 Statut de réponse:', res.status);

            if (!res.ok) {
                const errorText = await res.text();
                console.error('❌ Erreur backend:', errorText);

                let readableError = errorText;
                try {
                    const errorJson = JSON.parse(errorText);
                    readableError = errorJson.message || `Erreur ${res.status}`;
                } catch (e) {
                    readableError = `Erreur ${res.status}: ${errorText.substring(0, 100)}`;
                }

                throw new Error(readableError);
            }

            const result = await res.json();
            console.log('✅ Rendez-vous créé avec succès:', result);

            setSuccess('Rendez-vous créé avec succès !');

            // Réinitialiser le formulaire
            setFormData({
                patientId: '',
                medecinId: '',
                dateRendezVous: '',
                heureRdv: '',
                motif: '',
                typeRendezVous: 'CONSULTATION',
                status: 'PLANIFIE',
                notes: ''
            });

            // Attendre 1.5 secondes puis revenir à la liste
            setTimeout(() => {
                if (onCreated) onCreated();
            }, 1500);

        } catch (e) {
            console.error('🔥 Erreur création rendez-vous:', e);
            setError(e.message || 'Échec de la création du rendez-vous');
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };

    const inputClasses = "w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-colors";

    return (
        <div className="bg-white rounded-xl shadow-lg border border-gray-100">
            <div className="p-8 border-b border-gray-100">
                <div className="flex items-center justify-between">
                    <div>
                        <h2 className="text-2xl font-bold text-gray-800">Nouveau Rendez-vous</h2>
                        <p className="text-gray-500 text-sm mt-1">Planifier un nouveau rendez-vous médical</p>
                    </div>
                    <button
                        onClick={onCancel}
                        className="text-gray-400 hover:text-gray-600 p-2 hover:bg-gray-100 rounded-lg transition-colors"
                    >
                        <X className="w-6 h-6" />
                    </button>
                </div>
            </div>

            {/* Messages de succès/erreur */}
            {success && (
                <div className="mx-8 mt-6 bg-green-50 border-l-4 border-green-500 rounded-lg p-4 flex items-center space-x-3 shadow-sm">
                    <CheckCircle className="w-5 h-5 text-green-600" />
                    <p className="text-green-800 font-medium">{success}</p>
                </div>
            )}

            {error && (
                <div className="mx-8 mt-6 bg-red-50 border-l-4 border-red-500 rounded-lg p-4 flex items-start space-x-3 shadow-sm">
                    <AlertCircle className="w-5 h-5 text-red-600 mt-0.5" />
                    <div className="flex-1">
                        <p className="text-red-800 font-medium">{error}</p>
                    </div>
                    <button onClick={() => setError(null)} className="text-red-600 hover:text-red-800">
                        <X className="w-5 h-5" />
                    </button>
                </div>
            )}

            <form onSubmit={handleSubmit} className="p-8">
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                    {/* Patient */}
                    <div>
                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                            <User className="w-4 h-4 inline mr-2 text-indigo-600" />
                            Patient *
                        </label>
                        <select
                            value={formData.patientId}
                            onChange={(e) => {
                                console.log('👤 Patient sélectionné - ID:', e.target.value);
                                setFormData({ ...formData, patientId: e.target.value });
                            }}
                            className={inputClasses}
                            required
                        >
                            <option value="">Sélectionner un patient</option>
                            {patients && patients.length > 0 ? (
                                patients.map(p => {
                                    // ✅ Support des deux formats d'ID
                                    const id = p.idPatient || p.patientId || p.id;
                                    const prenom = p.prenom || p.firstName || '';
                                    const nom = p.nom || p.lastName || '';
                                    const email = p.email || '';

                                    return (
                                        <option key={id} value={id}>
                                            {prenom} {nom} {email ? `- ${email}` : ''}
                                        </option>
                                    );
                                })
                            ) : (
                                <option disabled>Aucun patient disponible</option>
                            )}
                        </select>
                    </div>

                    {/* Médecin */}
                    <div>
                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                            <Stethoscope className="w-4 h-4 inline mr-2 text-indigo-600" />
                            Médecin *
                        </label>
                        <select
                            value={formData.medecinId}
                            onChange={(e) => {
                                console.log('👨‍⚕️ Médecin sélectionné - ID:', e.target.value);
                                setFormData({ ...formData, medecinId: e.target.value });
                            }}
                            className={inputClasses}
                            required
                        >
                            <option value="">Sélectionner un médecin</option>
                            {medecins && medecins.length > 0 ? (
                                medecins.map(m => {
                                    // ✅ Support des deux formats d'ID
                                    const id = m.idMedecin || m.medecinId || m.id;
                                    const prenom = m.prenom || m.firstName || '';
                                    const nom = m.nom || m.lastName || '';
                                    const specialite = m.specialite || m.specialization || '';

                                    return (
                                        <option key={id} value={id}>
                                            Dr. {prenom} {nom} {specialite ? `- ${specialite}` : ''}
                                        </option>
                                    );
                                })
                            ) : (
                                <option disabled>Aucun médecin disponible</option>
                            )}
                        </select>
                    </div>

                    {/* Date */}
                    <div>
                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                            <Calendar className="w-4 h-4 inline mr-2 text-indigo-600" />
                            Date du Rendez-vous *
                        </label>
                        <input
                            type="date"
                            value={formData.dateRendezVous}
                            onChange={(e) => setFormData({ ...formData, dateRendezVous: e.target.value })}
                            min={new Date().toISOString().split('T')[0]}
                            className={inputClasses}
                            required
                        />
                    </div>

                    {/* Heure */}
                    <div>
                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                            <Clock className="w-4 h-4 inline mr-2 text-indigo-600" />
                            Heure *
                        </label>
                        <input
                            type="time"
                            value={formData.heureRdv}
                            onChange={(e) => setFormData({ ...formData, heureRdv: e.target.value })}
                            className={inputClasses}
                            required
                        />
                    </div>

                    {/* Type */}
                    <div>
                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                            <FileText className="w-4 h-4 inline mr-2 text-indigo-600" />
                            Type de Rendez-vous
                        </label>
                        <select
                            value={formData.typeRendezVous}
                            onChange={(e) => setFormData({ ...formData, typeRendezVous: e.target.value })}
                            className={inputClasses}
                        >
                            <option value="CONSULTATION">Consultation</option>
                            <option value="CONTROLE">Contrôle</option>
                            <option value="URGENCE">Urgence</option>
                            <option value="SUIVI">Suivi</option>
                        </select>
                    </div>

                    {/* Statut */}
                    <div>
                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                            <CheckCircle className="w-4 h-4 inline mr-2 text-indigo-600" />
                            Statut
                        </label>
                        <select
                            value={formData.status}
                            onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                            className={inputClasses}
                        >
                            <option value="PLANIFIE">Planifié</option>
                            <option value="CONFIRME">Confirmé</option>
                            <option value="ANNULE">Annulé</option>
                            <option value="TERMINE">Terminé</option>
                        </select>
                    </div>

                    {/* Motif */}
                    <div className="lg:col-span-2">
                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                            <FileText className="w-4 h-4 inline mr-2 text-indigo-600" />
                            Motif de Consultation *
                        </label>
                        <input
                            type="text"
                            value={formData.motif}
                            onChange={(e) => setFormData({ ...formData, motif: e.target.value })}
                            className={inputClasses}
                            placeholder="Ex: Consultation générale, Contrôle post-opératoire..."
                            required
                        />
                    </div>

                    {/* Notes */}
                    <div className="lg:col-span-2">
                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                            <FileText className="w-4 h-4 inline mr-2 text-indigo-600" />
                            Notes additionnelles
                        </label>
                        <textarea
                            value={formData.notes}
                            onChange={(e) => setFormData({ ...formData, notes: e.target.value })}
                            className={inputClasses}
                            placeholder="Notes complémentaires..."
                            rows="4"
                            maxLength="500"
                        />
                        <p className="text-xs text-gray-500 mt-1">
                            {formData.notes?.length || 0} / 500 caractères
                        </p>
                    </div>
                </div>

                {/* Boutons */}
                <div className="flex justify-end space-x-4 mt-10 pt-6 border-t border-gray-200">
                    <button
                        type="button"
                        onClick={onCancel}
                        disabled={loading}
                        className="px-6 py-3 border-2 border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-50 transition-colors disabled:opacity-50"
                    >
                        Annuler
                    </button>
                    <button
                        type="submit"
                        disabled={loading || !formData.patientId || !formData.medecinId || !formData.dateRendezVous || !formData.heureRdv}
                        className="px-6 py-3 bg-indigo-600 text-white rounded-lg font-semibold hover:bg-indigo-700 shadow-lg disabled:opacity-50 disabled:cursor-not-allowed flex items-center space-x-2 transition-all"
                    >
                        {loading && <Loader className="w-4 h-4 animate-spin" />}
                        {!loading && <Calendar className="w-4 h-4" />}
                        <span>{loading ? 'Création en cours...' : 'Créer le Rendez-vous'}</span>
                    </button>
                </div>
            </form>
        </div>
    );
}