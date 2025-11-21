import React, { useState, useEffect } from 'react';
import {
    Activity, Users, Calendar, Bell, Search, Menu, X, Settings, LogOut, Home,
    UserPlus, Edit, Trash2, List, BarChart3, AlertCircle, CheckCircle, Stethoscope,
    Loader, ChevronDown, ChevronRight, Clock, TrendingUp, TrendingDown, DollarSign,
    FileText, Phone, Mail, MapPin, Heart, Droplet, User, Building
} from 'lucide-react';
import RendezVous from './RendezVous';
import RendezVousForm from './RendezVousForm';
import RendezVousModal from '../../components/ui/RendezVousModal.jsx';
import RendezVousFilters from '../../components/ui/RendezVousFilters';

export default function MediConnectDashboard() {
    const [sidebarOpen, setSidebarOpen] = useState(true);
    const [activeMenu, setActiveMenu] = useState('dashboard');
    const [expandedMenus, setExpandedMenus] = useState({});
    const [showEditModal, setShowEditModal] = useState(false);
    const [selectedPatient, setSelectedPatient] = useState(null);
    const [showEditMedecinModal, setShowEditMedecinModal] = useState(false);
    const [selectedMedecin, setSelectedMedecin] = useState(null);
    const [success, setSuccess] = useState(null);
    const [error, setError] = useState(null);
    const [searchTerm, setSearchTerm] = useState('');
    const [searchTermMedecins, setSearchTermMedecins] = useState('');
    const [loading, setLoading] = useState(false);
    const [statistics, setStatistics] = useState(null);
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [patients, setPatients] = useState([]);
    const [medecins, setMedecins] = useState([]);

    const [filterStatus, setFilterStatus] = useState('tous');
    const [showAppointmentModal, setShowAppointmentModal] = useState(false);
    const [selectedAppointment, setSelectedAppointment] = useState(null);
    const [appointmentFormData, setAppointmentFormData] = useState({});
    const [filterType, setFilterType] = useState('all'); // 'all', 'patient', 'medecin'
    const [selectedFilterPatient, setSelectedFilterPatient] = useState('');
    const [selectedFilterMedecin, setSelectedFilterMedecin] = useState('');
    const [rendezvous, setRendezvous] = useState([]);
    const [patientStatistics, setPatientStatistics] = useState(null);
    const [doctorStatistics, setDoctorStatistics] = useState(null);
    const [appointmentStatistics, setAppointmentStatistics] = useState(null);
    const [billingStatistics, setBillingStatistics] = useState(null);
    const [loadingStats, setLoadingStats] = useState(false);
    const [newFacture, setNewFacture] = useState({
        patientId: '', medecinId: '', rendezVousId: '', amount: '', description: '',
        status: 'UNPAID', paymentMode: 'CASH'
    });
// États pour les statistiques (ajoutez après les états existants)

    const API_BASE_URL = 'http://localhost:8081/api/patients';
    const API_MEDECIN_URL = 'http://localhost:8082/api/doctors';
    const API_RDV_URL = 'http://localhost:8083/api/rendezvous';
    const API_BILLING_URL = 'http://localhost:8084/api/billings';

    const [factures, setFactures] = useState([]);
    const [showEditFactureModal, setShowEditFactureModal] = useState(false);
    const [selectedFacture, setSelectedFacture] = useState(null);
// --- FORMAT DATE : à mettre tout en haut du fichier ---
    const formatDate = (s) => {
        if (!s) return '';
        return new Date(s).toLocaleDateString('fr-FR');
    };

    // Fonction pour récupérer toutes les statistiques
    const fetchAllStatistics = async () => {
        setLoadingStats(true);
        try {
            await Promise.all([
                fetchPatientStatistics(),
                fetchDoctorStatistics(),
                fetchAppointmentStatistics(),
                fetchBillingStatistics()
            ]);
        } catch (error) {
            console.error('Erreur chargement statistiques:', error);
        } finally {
            setLoadingStats(false);
        }
    };

// Statistiques Patients
    const fetchPatientStatistics = async () => {
        try {
            const res = await fetch(`${API_BASE_URL}/statistics`, {
                headers: getHeaders()
            });
            if (res.ok) {
                const data = await res.json();
                setPatientStatistics(data);
            }
        } catch (error) {
            console.error('Erreur statistiques patients:', error);
        }
    };

// Statistiques Médecins
    const fetchDoctorStatistics = async () => {
        try {
            const res = await fetch(`${API_MEDECIN_URL}/statistics`, {
                headers: getHeaders()
            });
            if (res.ok) {
                const data = await res.json();
                setDoctorStatistics(data);
            }
        } catch (error) {
            console.error('Erreur statistiques médecins:', error);
        }
    };

// Statistiques Rendez-vous
    const fetchAppointmentStatistics = async () => {
        try {
            const res = await fetch(`${API_RDV_URL}/statistics`, {
                headers: getHeaders()
            });
            if (res.ok) {
                const data = await res.json();
                setAppointmentStatistics(data);
            }
        } catch (error) {
            console.error('Erreur statistiques RDV:', error);
        }
    };

// Statistiques Facturation
    const fetchBillingStatistics = async () => {
        try {
            const res = await fetch(`${API_BILLING_URL}/statistics`, {
                headers: getHeaders()
            });
            if (res.ok) {
                const data = await res.json();
                setBillingStatistics(data);
            }
        } catch (error) {
            console.error('Erreur statistiques facturation:', error);
        }
    };
// 2️⃣ Ajoutez cette fonction pour récupérer les factures
// 2️⃣ Ajoutez cette fonction pour récupérer les factures
    const fetchFactures = async () => {
        setLoading(true);
        setError(null);
        try {
            const res = await fetch(API_BILLING_URL, { headers: getHeaders() });

            if (res.status === 401) {
                setError('Session expirée. Veuillez vous reconnecter.');
                handleLogout();
                return;
            }

            if (!res.ok) {
                const errorText = await res.text();
                console.error('❌ Erreur chargement factures:', errorText);
                throw new Error(`Erreur ${res.status}`);
            }

            const data = await res.json();
            console.log('✅ Factures reçues:', data);

            setFactures(Array.isArray(data) ? data : (data.content || []));
        } catch (e) {
            console.error('🔥 Erreur fetchFactures:', e);
            setError(e.message || 'Erreur chargement factures');
        } finally {
            setLoading(false);
        }
    };

// 3️⃣ Modifiez le useEffect pour charger les factures
    useEffect(() => {
        if (activeMenu === 'dashboard') {
            fetchAllStatistics();
        }

        fetchPatients();

        if (activeMenu === 'doctors-list' || activeMenu === 'add-doctor' ||
            activeMenu === 'add-invoice' || activeMenu === 'appointments-list') {
            fetchMedecins();
        }

        if (activeMenu === 'appointments-list' || activeMenu === 'add-invoice') {
            fetchRendezvous();
        }

        if (activeMenu === 'invoices-list' || activeMenu === 'add-invoice') {
            fetchFactures();
        }
    }, [currentPage, activeMenu]);
    const handleEditFacture = async () => {
        console.log('🔧 Début modification facture');
        console.log('📋 Données complètes:', selectedFacture);

        // ✅ Validation améliorée
        if (!selectedFacture || !selectedFacture.id) {
            setError('ID de facture manquant');
            console.error('❌ selectedFacture:', selectedFacture);
            return;
        }

        if (!selectedFacture.amount || parseFloat(selectedFacture.amount) <= 0) {
            setError('Le montant doit être supérieur à 0');
            return;
        }

        setLoading(true);
        setError(null);

        try {
            const payload = {
                patientId: parseInt(selectedFacture.patientId),
                medecinId: parseInt(selectedFacture.medecinId),
                rendezVousId: parseInt(selectedFacture.rendezVousId),
                amount: parseFloat(selectedFacture.amount),
                description: selectedFacture.description || '',
                status: selectedFacture.status,
                paymentMode: selectedFacture.paymentMode
            };

            console.log('📤 Payload modification:', payload);
            console.log('🌐 URL:', `${API_BILLING_URL}/${selectedFacture.id}`);

            const res = await fetch(`${API_BILLING_URL}/${selectedFacture.id}`, {
                method: 'PUT',
                headers: getHeaders(),
                body: JSON.stringify(payload)
            });

            console.log('📥 Statut réponse:', res.status);

            if (!res.ok) {
                const errorText = await res.text();
                console.error('❌ Erreur backend:', errorText);
                throw new Error(errorText || `Erreur ${res.status}`);
            }

            const result = await res.json();
            console.log('✅ Facture modifiée:', result);

            setSuccess('Facture modifiée avec succès !');
            setShowEditFactureModal(false);
            setSelectedFacture(null);

            await fetchFactures();
            setTimeout(() => setSuccess(null), 3000);

        } catch (e) {
            console.error('🔥 Erreur modification facture:', e);
            setError(e.message || 'Échec modification facture');
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };
    const handleDeleteFacture = async (id) => {
        console.log('🗑️ Tentative suppression facture ID:', id);

        if (!id) {
            setError('ID de facture manquant');
            return;
        }

        if (!window.confirm('Êtes-vous sûr de vouloir supprimer cette facture ?')) {
            return;
        }

        setLoading(true);
        setError(null);

        try {
            const url = `${API_BILLING_URL}/${id}`;
            console.log('🌐 URL DELETE:', url);

            const res = await fetch(url, {
                method: 'DELETE',
                headers: getHeaders()
            });

            console.log('📥 Statut réponse:', res.status);

            if (!res.ok) {
                const errorText = await res.text();
                console.error('❌ Erreur backend:', errorText);
                throw new Error(errorText || 'Erreur suppression');
            }

            setSuccess('Facture supprimée avec succès !');
            await fetchFactures();
            setTimeout(() => setSuccess(null), 3000);

        } catch (e) {
            console.error('❌ Erreur suppression facture:', e);
            setError(e.message || 'Erreur suppression facture');
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };
// Fonction pour ouvrir le modal d'édition
    const openEditFactureModal = (facture) => {
        console.log('🔓 Ouverture modal édition facture:', facture);

        setSelectedFacture({
            id: facture.id,  // ✅ CRUCIAL: Ajouter l'ID
            patientId: facture.patientId,
            medecinId: facture.medecinId,
            rendezVousId: facture.rendezVousId,
            amount: facture.amount,
            description: facture.description || '',
            status: facture.status,
            paymentMode: facture.paymentMode
        });

        console.log('📝 Facture sélectionnée:', {
            id: facture.id,
            patientId: facture.patientId,
            medecinId: facture.medecinId
        });

        setShowEditFactureModal(true);
    };

// Fonction pour télécharger le bordereau PDF
    const handleDownloadBordereau = async (factureId) => {
        console.log('📥 Tentative téléchargement bordereau - Facture ID:', factureId);

        try {
            setLoading(true);
            setError(null);

            const url = `${API_BILLING_URL}/${factureId}/bordereau`;
            console.log('🌐 URL:', url);

            const headers = getHeaders();
            console.log('🔑 Headers:', headers);

            const res = await fetch(url, {
                method: 'GET',
                headers: headers
            });

            console.log('📥 Statut réponse:', res.status);
            console.log('📋 Headers réponse:', Object.fromEntries(res.headers.entries()));

            if (res.status === 403) {
                console.error('❌ 403 Forbidden - Vérifier CORS et authentification');
                throw new Error('Accès refusé. Vérifiez vos permissions.');
            }

            if (res.status === 401) {
                console.error('❌ 401 Unauthorized - Token invalide');
                throw new Error('Session expirée. Veuillez vous reconnecter.');
            }

            if (!res.ok) {
                const errorText = await res.text();
                console.error('❌ Erreur HTTP:', errorText);
                throw new Error(`Erreur ${res.status}: ${errorText}`);
            }

            // Récupérer le blob PDF
            const blob = await res.blob();
            console.log('✅ Blob reçu:', blob.size, 'bytes, type:', blob.type);

            // Vérifier que c'est bien un PDF
            if (blob.type !== 'application/pdf') {
                console.error('❌ Type incorrect:', blob.type);
                throw new Error('Le fichier reçu n\'est pas un PDF');
            }

            // Créer un lien de téléchargement
            const blobUrl = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = blobUrl;
            a.download = `Bordereau_Facture_${factureId}.pdf`;
            document.body.appendChild(a);
            a.click();

            // Nettoyer
            window.URL.revokeObjectURL(blobUrl);
            document.body.removeChild(a);

            console.log('✅ Téléchargement réussi');
            setSuccess('Bordereau téléchargé avec succès !');
            setTimeout(() => setSuccess(null), 3000);

        } catch (e) {
            console.error('🔥 Erreur complète:', e);
            setError(e.message || 'Erreur lors du téléchargement du bordereau');
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };

// 5️⃣ Fonction de rendu de la liste des factures
    const renderInvoicesList = () => {
        const getStatusBadge = (status) => {
            switch (status) {
                case 'PAID':
                    return <span className="inline-flex items-center px-3 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800">✅ Payée</span>;
                case 'UNPAID':
                    return <span className="inline-flex items-center px-3 py-1 text-xs font-semibold rounded-full bg-red-100 text-red-800">❌ Non Payée</span>;
                case 'PARTIALLY_PAID':
                    return <span className="inline-flex items-center px-3 py-1 text-xs font-semibold rounded-full bg-orange-100 text-orange-800">⚠️ Partielle</span>;
                case 'CANCELLED':
                    return <span className="inline-flex items-center px-3 py-1 text-xs font-semibold rounded-full bg-gray-100 text-gray-800">🚫 Annulée</span>;
                default:
                    return <span className="inline-flex items-center px-3 py-1 text-xs font-semibold rounded-full bg-gray-100 text-gray-800">{status}</span>;
            }
        };

        const getPaymentModeBadge = (mode) => {
            switch (mode) {
                case 'CASH':
                    return '💵 Espèces';
                case 'CARD':
                    return '💳 Carte';
                case 'CHECK':
                    return '📝 Chèque';
                case 'TRANSFER':
                    return '🏦 Virement';
                case 'INSURANCE':
                    return '🏥 Assurance';
                default:
                    return mode;
            }
        };

        return (
            <div className="bg-white rounded-xl shadow-md border border-gray-100">
                <div className="p-6 border-b border-gray-200">
                    <div className="flex items-center justify-between mb-4">
                        <h2 className="text-xl font-bold text-gray-800">Liste des Factures</h2>
                        <button
                            onClick={() => setActiveMenu('add-invoice')}
                            className="bg-gradient-to-r from-green-600 to-emerald-600 text-white px-5 py-2.5 rounded-lg hover:from-green-700 hover:to-emerald-700 flex items-center space-x-2 shadow-md transition-all"
                        >
                            <DollarSign className="w-4 h-4" />
                            <span className="font-medium">Nouvelle Facture</span>
                        </button>
                    </div>

                    {/* Statistiques rapides */}
                    <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mt-6">
                        <div className="bg-gradient-to-br from-green-50 to-emerald-50 p-4 rounded-lg border border-green-200">
                            <p className="text-sm text-gray-600 mb-1">Total Factures</p>
                            <p className="text-2xl font-bold text-green-700">{factures.length}</p>
                        </div>
                        <div className="bg-gradient-to-br from-blue-50 to-cyan-50 p-4 rounded-lg border border-blue-200">
                            <p className="text-sm text-gray-600 mb-1">Montant Total</p>
                            <p className="text-2xl font-bold text-blue-700">
                                {factures.reduce((sum, f) => sum + (parseFloat(f.amount) || 0), 0).toFixed(2)} MAD
                            </p>
                        </div>
                        <div className="bg-gradient-to-br from-emerald-50 to-green-50 p-4 rounded-lg border border-emerald-200">
                            <p className="text-sm text-gray-600 mb-1">Payées</p>
                            <p className="text-2xl font-bold text-emerald-700">
                                {factures.filter(f => f.status === 'PAID').length}
                            </p>
                        </div>
                        <div className="bg-gradient-to-br from-red-50 to-rose-50 p-4 rounded-lg border border-red-200">
                            <p className="text-sm text-gray-600 mb-1">Non Payées</p>
                            <p className="text-2xl font-bold text-red-700">
                                {factures.filter(f => f.status === 'UNPAID').length}
                            </p>
                        </div>
                    </div>
                </div>

                <div className="overflow-x-auto">
                    <table className="w-full">
                        <thead className="bg-gradient-to-r from-gray-50 to-gray-100">
                        <tr>
                            {['N° Facture', 'Patient', 'Médecin', 'Date', 'Montant', 'Mode Paiement', 'Statut', 'Actions'].map(h => (
                                <th key={h} className="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase">{h}</th>
                            ))}
                        </tr>
                        </thead>
                        <tbody className="divide-y divide-gray-200">
                        {loading ? (
                            <tr>
                                <td colSpan="8" className="px-6 py-12 text-center">
                                    <Loader className="w-8 h-8 text-green-600 animate-spin mx-auto" />
                                    <p className="text-gray-500 mt-2">Chargement...</p>
                                </td>
                            </tr>
                        ) : factures.length === 0 ? (
                            <tr>
                                <td colSpan="8" className="px-6 py-12 text-center">
                                    <FileText className="w-16 h-16 text-gray-300 mx-auto mb-4" />
                                    <p className="text-gray-500 text-lg">Aucune facture trouvée</p>
                                    <button
                                        onClick={() => setActiveMenu('add-invoice')}
                                        className="mt-4 text-green-600 hover:text-green-700 font-medium"
                                    >
                                        Créer votre première facture →
                                    </button>
                                </td>
                            </tr>
                        ) : (
                            factures.map(f => {
                                const patient = patients.find(p => p.id === f.patientId);
                                const medecin = medecins.find(m => m.id === f.medecinId);

                                return (
                                    <tr key={f.id} className="hover:bg-green-50 transition-colors">
                                        <td className="px-6 py-4 whitespace-nowrap">
                                            <span className="bg-green-100 text-green-800 px-3 py-1 rounded-full text-sm font-bold">
                                                #{f.id}
                                            </span>
                                        </td>
                                        <td className="px-6 py-4">
                                            <div className="flex items-center space-x-3">
                                                <div className="w-10 h-10 bg-gradient-to-br from-blue-500 to-blue-600 rounded-full flex items-center justify-center text-white text-sm font-bold shadow-md">
                                                    {patient?.firstName?.charAt(0)}{patient?.lastName?.charAt(0)}
                                                </div>
                                                <div>
                                                    <p className="font-semibold text-gray-800">{patient?.firstName} {patient?.lastName}</p>
                                                    <p className="text-xs text-gray-500">{patient?.email}</p>
                                                </div>
                                            </div>
                                        </td>
                                        <td className="px-6 py-4">
                                            <div>
                                                <p className="font-semibold text-gray-800">Dr. {medecin?.firstName} {medecin?.lastName}</p>
                                                <p className="text-xs text-gray-500">{medecin?.specialization}</p>
                                            </div>
                                        </td>
                                        <td className="px-6 py-4 text-gray-700 font-medium">
                                            {formatDate(f.createdAt || f.dateCreation)}
                                        </td>
                                        <td className="px-6 py-4">
                                            <span className="text-lg font-bold text-green-700">
                                                {parseFloat(f.amount).toFixed(2)} MAD
                                            </span>
                                        </td>
                                        <td className="px-6 py-4 text-sm text-gray-700">
                                            {getPaymentModeBadge(f.paymentMode)}
                                        </td>
                                        <td className="px-6 py-4">
                                            {getStatusBadge(f.status)}
                                        </td>
                                        <td className="px-6 py-4">
                                            <div className="flex items-center space-x-2">
                                                {/* Bouton Télécharger Bordereau */}
                                                <button
                                                    onClick={() => handleDownloadBordereau(f.id)}
                                                    className="text-purple-600 hover:text-purple-800 p-2 hover:bg-purple-50 rounded-lg transition-colors"
                                                    title="Télécharger le bordereau"
                                                >
                                                    <FileText className="w-5 h-5" />
                                                </button>

                                                {/* Bouton Modifier */}
                                                <button
                                                    onClick={() => {
                                                        console.log('🖱️ Clic bouton modifier - Facture:', f);
                                                        openEditFactureModal(f);
                                                    }}
                                                    className="text-blue-600 hover:text-blue-800 p-2 hover:bg-blue-50 rounded-lg transition-colors"
                                                    title="Modifier"
                                                >
                                                    <Edit className="w-5 h-5" />
                                                </button>
                                                {/* Bouton Supprimer */}
                                                <button
                                                    onClick={() => handleDeleteFacture(f.id)}
                                                    className="text-red-600 hover:text-red-800 p-2 hover:bg-red-50 rounded-lg transition-colors"
                                                    title="Supprimer"
                                                >
                                                    <Trash2 className="w-5 h-5" />
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                );
                            })
                        )}
                        </tbody>
                    </table>
                </div>
            </div>
        );
    };

// Fonction pour récupérer les statistiques médecins

    // 6️⃣ Remplacez la ligne dans le render principal
    {activeMenu === 'invoices-list' && renderInvoicesList()}

// 7️⃣ Ajoutez le modal d'édition avant la fermeture du composant (après les autres modals)
    {showEditFactureModal && selectedFacture && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4 backdrop-blur-sm">
            <div className="bg-white rounded-xl shadow-2xl p-8 w-full max-w-2xl max-h-[90vh] overflow-y-auto border border-gray-200">
                <div className="flex items-center justify-between mb-6">
                    <h2 className="text-2xl font-bold text-gray-800">Modifier Facture #{selectedFacture.id}</h2>
                    <button
                        onClick={() => { setShowEditFactureModal(false); setSelectedFacture(null); }}
                        className="text-gray-400 hover:text-gray-600 p-2 hover:bg-gray-100 rounded-lg transition-colors"
                    >
                        <X className="w-6 h-6" />
                    </button>
                </div>

                <div className="space-y-6">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                        {/* Montant */}
                        <div className="md:col-span-2">
                            <label className="block text-sm font-semibold text-gray-700 mb-2">
                                <DollarSign className="w-4 h-4 inline mr-2" />
                                Montant (MAD) *
                            </label>
                            <input
                                type="number"
                                step="0.01"
                                min="0"
                                value={selectedFacture.amount}
                                onChange={(e) => setSelectedFacture({ ...selectedFacture, amount: e.target.value })}
                                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                            />
                        </div>

                        {/* Mode de Paiement */}
                        <div>
                            <label className="block text-sm font-semibold text-gray-700 mb-2">Mode de Paiement *</label>
                            <select
                                value={selectedFacture.paymentMode}
                                onChange={(e) => setSelectedFacture({ ...selectedFacture, paymentMode: e.target.value })}
                                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                            >
                                <option value="CASH">💵 Espèces</option>
                                <option value="CARD">💳 Carte Bancaire</option>
                                <option value="CHECK">📝 Chèque</option>
                                <option value="TRANSFER">🏦 Virement</option>
                                <option value="INSURANCE">🏥 Assurance</option>
                            </select>
                        </div>

                        {/* Statut */}
                        <div>
                            <label className="block text-sm font-semibold text-gray-700 mb-2">Statut *</label>
                            <select
                                value={selectedFacture.status}
                                onChange={(e) => setSelectedFacture({ ...selectedFacture, status: e.target.value })}
                                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                            >
                                <option value="UNPAID">❌ Non Payée</option>
                                <option value="PAID">✅ Payée</option>
                                <option value="PARTIALLY_PAID">⚠️ Partiellement Payée</option>
                                <option value="CANCELLED">🚫 Annulée</option>
                            </select>
                        </div>
                    </div>

                    {/* Description */}
                    <div>
                        <label className="block text-sm font-semibold text-gray-700 mb-2">Description</label>
                        <textarea
                            value={selectedFacture.description || ''}
                            onChange={(e) => setSelectedFacture({ ...selectedFacture, description: e.target.value })}
                            className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                            rows="4"
                            maxLength="500"
                        />
                    </div>

                    <div className="flex justify-end space-x-4 pt-6 border-t border-gray-200">
                        <button
                            onClick={() => { setShowEditFactureModal(false); setSelectedFacture(null); }}
                            className="px-6 py-3 border-2 border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-50 transition-colors"
                        >
                            Annuler
                        </button>
                        <button
                            onClick={handleEditFacture}
                            disabled={loading}
                            className="px-6 py-3 bg-green-600 text-white rounded-lg font-medium hover:bg-green-700 shadow-md transition-all disabled:opacity-50 flex items-center space-x-2"
                        >
                            {loading && <Loader className="w-4 h-4 animate-spin" />}
                            <span>Enregistrer</span>
                        </button>
                    </div>
                </div>
            </div>
        </div>
    )}
    const BLOOD_UI_TO_ENUM = {
        'A+': 'A_POSITIVE',  'A-': 'A_NEGATIVE',
        'B+': 'B_POSITIVE',  'B-': 'B_NEGATIVE',
        'AB+': 'AB_POSITIVE','AB-': 'AB_NEGATIVE',
        'O+': 'O_POSITIVE',  'O-': 'O_NEGATIVE',
    };
    const BLOOD_ENUM_TO_UI = Object.fromEntries(
        Object.entries(BLOOD_UI_TO_ENUM).map(([ui, en]) => [en, ui])
    );

    const fromApi = (p) => ({
        ...p,
        phoneNumber: p.phoneNumber ?? p.phone ?? '',
        cin: p.cin ?? '',
        isActive: p.isActive ?? p.active ?? true,
        bloodType: BLOOD_ENUM_TO_UI[p.bloodType] ?? p.bloodType,
    });

    const toApi = (p) => ({
        id: p.id,
        firstName: p.firstName?.trim(),
        lastName: p.lastName?.trim(),
        email: p.email?.trim(),
        phoneNumber: p.phoneNumber?.trim(),
        cin: p.cin?.trim(),
        dateOfBirth: p.dateOfBirth || null,
        gender: p.gender,
        bloodType: BLOOD_UI_TO_ENUM[p.bloodType] ?? p.bloodType,
        address: p.address || null,
        emergencyContact: p.emergencyContact || null,
        allergies: p.allergies || null,
        medicalHistory: p.medicalHistory || null,
        isActive: p.isActive ?? true,
    });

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


    const handleLogout = () => {
        localStorage.removeItem('token');
        localStorage.removeItem('authToken');
        sessionStorage.removeItem('authToken');
        window.location.href = '/login';
    };

    const [newPatient, setNewPatient] = useState({
        firstName: '', lastName: '', cin: '', dateOfBirth: '', gender: 'MALE',
        email: '', phoneNumber: '', address: '', bloodType: 'O-',
        emergencyContact: '', allergies: '', medicalHistory: ''
    });

    const [newMedecin, setNewMedecin] = useState({
        firstName: '', lastName: '', dateOfBirth: '', gender: 'MALE',
        phoneNumber: '', professionalEmail: '', registrationNumber: '', specialization: ''
    });
// États pour la recherche de RDV par patient et médecin
    const [filteredRendezvousByPatientAndMedecin, setFilteredRendezvousByPatientAndMedecin] = useState([]);
    const [loadingFilteredRdv, setLoadingFilteredRdv] = useState(false);

// Fonction pour récupérer les rendez-vous d'un patient avec un médecin spécifique
    const fetchRendezvousByPatientAndMedecin = async (patientId, medecinId) => {
        console.log('🔍 Recherche RDV - Patient:', patientId, 'Médecin:', medecinId);

        if (!patientId || !medecinId) {
            console.warn('⚠️ Patient ID ou Médecin ID manquant');
            setFilteredRendezvousByPatientAndMedecin([]);
            return;
        }

        setLoadingFilteredRdv(true);
        setError(null);

        try {
            const url = `${API_RDV_URL}/patient/${patientId}/medecin/${medecinId}`;
            console.log('🌐 URL appelée:', url);

            const res = await fetch(url, { headers: getHeaders() });

            console.log('📥 Statut réponse:', res.status);

            if (res.status === 401) {
                setError('Session expirée. Veuillez vous reconnecter.');
                handleLogout();
                return;
            }

            if (!res.ok) {
                const errorText = await res.text();
                console.error('❌ Erreur HTTP:', errorText);
                throw new Error(`Erreur ${res.status}`);
            }

            const data = await res.json();
            console.log('✅ Rendez-vous reçus:', data);
            console.log('📊 Nombre:', data.length);

            // Normaliser les données si nécessaire
            const normalizedData = data.map(rdv => ({
                ...rdv,
                idRendezVous: rdv.idRendezVous || rdv.id,
                patientId: rdv.patientId || rdv.idPatient,
                medecinId: rdv.medecinId || rdv.idMedecin
            }));

            setFilteredRendezvousByPatientAndMedecin(normalizedData);

            if (normalizedData.length === 0) {
                console.log('⚠️ Aucun RDV trouvé');
            }

        } catch (e) {
            console.error('🔥 Erreur fetchRendezvousByPatientAndMedecin:', e);
            setError('Erreur lors du chargement des rendez-vous');
            setFilteredRendezvousByPatientAndMedecin([]);
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoadingFilteredRdv(false);
        }
    };
    const menuItems = [
        { id: 'dashboard', label: 'Dashboard', icon: Home },
        {
            id: 'patients',
            label: 'Patients',
            icon: Users,
            subItems: [
                { id: 'patients-list', label: 'Liste des Patients', icon: List },
                { id: 'add-patient', label: 'Ajouter Patient', icon: UserPlus },
            ]
        },
        {
            id: 'doctors',
            label: 'Médecins',
            icon: Stethoscope,
            subItems: [
                { id: 'doctors-list', label: 'Liste des Médecins', icon: List },
                { id: 'add-doctor', label: 'Ajouter Médecin', icon: UserPlus },
            ]
        },
        {
            id: 'appointments',
            label: 'Rendez-vous',
            icon: Calendar,
            subItems: [
                { id: 'appointments-list', label: 'Liste des RDV', icon: List },
                { id: 'add-appointment', label: 'Nouveau RDV', icon: Calendar },
            ]
        },
        {
            id: 'billing',
            label: 'Facturation',
            icon: BarChart3,
            subItems: [
                { id: 'invoices-list', label: 'Liste des Factures', icon: List },
                { id: 'add-invoice', label: 'Nouvelle Facture', icon: UserPlus },
            ]
        },
    ];

    const bloodTypes = ['A+','A-','B+','B-','AB+','AB-','O+','O-'];

    const toggleMenu = (menuId) => {
        setExpandedMenus(prev => ({
            ...prev,
            [menuId]: !prev[menuId]
        }));
    };

    // NOUVEAU bloc de code (environ lignes 1326-1327)
    useEffect(() => {
        fetchPatients();
        fetchStatistics();

        // 1. Déclencher fetchMedecins pour les pages Docteurs, Facture, ET RDV (pour les filtres)
        if (activeMenu === 'doctors-list' || activeMenu === 'add-doctor' ||
            activeMenu === 'add-invoice' || activeMenu === 'appointments-list') {
            fetchMedecins();
        }

        // 2. Déclencher fetchRendezvous pour la Liste des RDV ET la création de Facture
        if (activeMenu === 'appointments-list' || activeMenu === 'add-invoice') {
            fetchRendezvous();
        }

    }, [currentPage, activeMenu]);

    const fetchPatients = async () => {
        setLoading(true);
        setError(null);
        try {
            const url = `${API_BASE_URL}?page=${currentPage}&size=20&sort=registrationDate,desc`;
            const res = await fetch(url, { headers: getHeaders() });

            if (res.status === 401) {
                setError('Session expirée. Veuillez vous reconnecter.');
                handleLogout();
                return;
            }
            if (!res.ok) throw new Error((await res.text()) || `Erreur ${res.status}`);

            const data = await res.json();
            const raw = Array.isArray(data) ? data : (data.content || []);
            setPatients(raw.map(fromApi));
            setTotalPages(Array.isArray(data) ? 1 : (data.totalPages || 1));
        } catch (e) {
            setError(e.message || 'Erreur chargement patients');
        } finally {
            setLoading(false);
        }
    };

    const fetchStatistics = async () => {
        try {
            const res = await fetch(`${API_BASE_URL}/statistics`, { headers: getHeaders() });
            if (!res.ok) return;
            const data = await res.json();
            setStatistics(data);
        } catch {
            /* ignore */
        }
    };

    // Normaliser les données médecins du backend
    // Normaliser les données médecins du backend
    const fromMedecinApi = (m) => ({
        ...m,
        phoneNumber: m.phoneNumber ?? m.phone ?? '',
        professionalEmail: m.professionalEmail ?? m.email ?? '',
        isActive: m.isActive ?? m.active ?? true,
    });

    const fetchMedecins = async () => {
        setLoading(true);
        setError(null);
        try {
            const headers = getHeaders();
            console.log('🔑 Headers envoyés:', headers);

            // Utiliser la pagination comme pour les patients
            const url = `${API_MEDECIN_URL}?page=0&size=100&sort=createdAt,desc`;
            console.log('🌐 URL appelée:', url);

            const res = await fetch(url, { headers });

            if (res.status === 401) {
                setError('Session expirée. Veuillez vous reconnecter.');
                handleLogout();
                return;
            }

            if (!res.ok) {
                const errorText = await res.text();
                console.error('❌ Erreur HTTP', res.status, ':', errorText);
                throw new Error(`Erreur ${res.status}: ${errorText || 'Erreur chargement médecins'}`);
            }

            const data = await res.json();
            console.log('✅ Médecins reçus du backend:', data);

            // Extraire le contenu de la page
            const rawMedecins = Array.isArray(data) ? data : (data.content || []);
            console.log('📋 Nombre de médecins:', rawMedecins.length);

            setMedecins(rawMedecins.map(fromMedecinApi));
        } catch (e) {
            console.error('🔥 Erreur fetchMedecins:', e);
            setError(e.message || 'Erreur chargement médecins');
        } finally {
            setLoading(false);
        }
    };
    const fetchRendezvous = async () => {
        try {
            const res = await fetch(API_RDV_URL, { headers: getHeaders() });
            if (!res.ok) throw new Error('Erreur chargement rendez-vous');
            const data = await res.json();
            setRendezvous(Array.isArray(data) ? data : (data.content || []));
        } catch (e) {
            setError(e.message);
        }
    };

    const handleSearch = async (term) => {
        setSearchTerm(term);
        if (!term.trim()) { fetchPatients(); return; }
        setLoading(true);
        try {
            const res = await fetch(
                `${API_BASE_URL}/search?q=${encodeURIComponent(term)}&page=0&size=20`,
                { headers: getHeaders() }
            );
            if (!res.ok) throw new Error((await res.text()) || 'Erreur recherche');
            const data = await res.json();
            const raw = Array.isArray(data) ? data : (data.content || []);
            setPatients(raw.map(fromApi));
            setTotalPages(Array.isArray(data) ? 1 : (data.totalPages || 1));
            setCurrentPage(0);
        } catch (e) {
            setError(e.message);
        } finally {
            setLoading(false);
        }
    };

    const formatBloodType = (v) => v || '';
    const calculateAge = (dob) => {
        if (!dob) return '';
        const d = new Date(dob);
        const t = new Date();
        let a = t.getFullYear() - d.getFullYear();
        const m = t.getMonth() - d.getMonth();
        if (m < 0 || (m === 0 && t.getDate() < d.getDate())) a--;
        return a;
    };

    const handleAddPatient = async () => {
        if (!newPatient.firstName || !newPatient.lastName || !newPatient.email || !newPatient.phoneNumber || !newPatient.cin) {
            setError('Veuillez remplir tous les champs obligatoires (y compris le CIN)'); return;
        }
        setLoading(true); setError(null);
        try {
            const payload = toApi(newPatient);
            const res = await fetch(API_BASE_URL, {
                method: 'POST', headers: getHeaders(), body: JSON.stringify(payload)
            });
            if (!res.ok) throw new Error((await res.text()) || `Erreur ${res.status}`);

            await res.json();
            setSuccess('Patient créé avec succès !');
            setNewPatient({
                firstName:'', lastName:'', cin:'', dateOfBirth:'', gender:'MALE',
                email:'', phoneNumber:'', address:'', bloodType:'O-',
                emergencyContact:'', allergies:'', medicalHistory:''
            });
            setActiveMenu('patients-list');
            await fetchPatients(); await fetchStatistics();
            setTimeout(() => setSuccess(null), 3000);
        } catch (e) {
            setError(e.message || 'Échec création');
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };

    const handleEditPatient = async () => {
        if (!selectedPatient.firstName || !selectedPatient.lastName || !selectedPatient.email ||
            !selectedPatient.phoneNumber || !selectedPatient.cin) {
            setError('Veuillez remplir tous les champs obligatoires (y compris le CIN)'); return;
        }
        setLoading(true);
        try {
            const payload = toApi(selectedPatient);
            const res = await fetch(`${API_BASE_URL}/${selectedPatient.id}`, {
                method: 'PUT', headers: getHeaders(), body: JSON.stringify(payload)
            });
            if (!res.ok) throw new Error((await res.text()) || 'Erreur modification');

            setSuccess('Patient modifié avec succès !');
            setShowEditModal(false); setSelectedPatient(null);
            await fetchPatients(); await fetchStatistics();
            setTimeout(() => setSuccess(null), 3000);
        } catch (e) {
            setError(e.message);
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };

    const handleDeletePatient = async (id) => {
        if (!window.confirm('Êtes-vous sûr de vouloir désactiver ce patient ?')) return;
        setLoading(true);
        try {
            const res = await fetch(`${API_BASE_URL}/${id}`, { method: 'DELETE', headers: getHeaders() });
            if (!res.ok) throw new Error((await res.text()) || 'Erreur désactivation');

            setSuccess('Patient désactivé avec succès !');
            await fetchPatients(); await fetchStatistics();
            setTimeout(() => setSuccess(null), 3000);
        } catch (e) {
            setError(e.message);
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };
    // Dans Dashboard.jsx (à ajouter avec les autres gestionnaires d'événements)

    // Fonctions pour la gestion des Rendez-vous

    const closeAppointmentModal = () => {
        setShowAppointmentModal(false);
        setSelectedAppointment(null);
        setAppointmentFormData({});
        setError(null);
        setSuccess(null);
    };

// Fonction d'ouverture de la modale d'édition (Correction de la ReferenceError)
    const openEditAppointmentModal = (rdv) => {
        console.log('🔓 Ouverture modal édition:', rdv);

        setSelectedAppointment(rdv);

        // ✅ Extraire les IDs avec tous les cas possibles
        const patientId = rdv.patientId || rdv.idPatient;
        const medecinId = rdv.medecinId || rdv.idMedecin;

        // ✅ Pré-remplir le formulaire
        const formData = {
            dateRendezVous: rdv.dateRendezVous || '',
            heureRdv: rdv.heureRdv || rdv.heureRendezVous || '',
            patientId: patientId,
            idPatient: patientId,  // ✅ CORRECTION: utiliser patientId au lieu de p.id
            medecinId: medecinId,
            idMedecin: medecinId,
            motif: rdv.motif || '',
            status: rdv.status || 'PLANIFIE',
            typeRendezVous: rdv.typeRendezVous || 'CONSULTATION',
            notes: rdv.notes || ''
        };

        console.log('📝 FormData pré-rempli:', formData);
        setAppointmentFormData(formData);
        setShowAppointmentModal(true);
    };
// Fonction de suppression de rendez-vous (Correction de l'URL et de l'ID)
    const handleDeleteAppointment = async (idRendezVous) => {
        if (!idRendezVous) {
            setError('ID de rendez-vous invalide');
            return;
        }

        if (!window.confirm('Êtes-vous sûr de vouloir supprimer ce rendez-vous ?')) return;

        setLoading(true);
        setError(null);
        setSuccess(null);

        // ✅ CORRECTION: Utiliser l'URL correcte pour la suppression
        const API_URL = `http://localhost:8083/api/rendezvous/${idRendezVous}`;

        try {
            const res = await fetch(API_URL, {
                method: 'DELETE',  // ✅ Utiliser DELETE au lieu de PUT
                headers: getHeaders()
                // ✅ Pas de body pour une suppression
            });

            if (!res.ok) {
                const errorText = await res.text();
                console.error('❌ Erreur backend:', errorText);
                throw new Error(`Échec de la suppression (Statut: ${res.status}). ${errorText.substring(0, 100)}`);
            }

            setSuccess(`Rendez-vous supprimé avec succès.`);
            await fetchRendezvous(); // Recharger la liste

        } catch (e) {
            console.error("❌ Erreur de suppression du RDV:", e);
            setError(e.message || 'Impossible de supprimer le rendez-vous.');
        } finally {
            setLoading(false);
        }
    };

// Fonction d'enregistrement des modifications de rendez-vous (Après édition)
    const handleEditAppointment = async () => {
        console.log('🔧 Début de handleEditAppointment');
        console.log('📋 FormData actuel:', appointmentFormData);
        console.log('📋 SelectedAppointment:', selectedAppointment);

        setLoading(true);
        setError(null);
        setSuccess(null);

        // ✅ Validation améliorée
        if (!selectedAppointment?.idRendezVous && !selectedAppointment?.id) {
            setError("ID de rendez-vous manquant");
            setLoading(false);
            return;
        }

        // ✅ Extraire l'ID correctement
        const idRendezVous = selectedAppointment.idRendezVous || selectedAppointment.id;

        // ✅ Validation des champs obligatoires
        const patientId = appointmentFormData.patientId || appointmentFormData.idPatient;
        const medecinId = appointmentFormData.medecinId || appointmentFormData.idMedecin;

        if (!patientId || !medecinId || !appointmentFormData.dateRendezVous || !appointmentFormData.heureRdv) {
            setError("Veuillez remplir tous les champs obligatoires (Patient, Médecin, Date, Heure)");
            setLoading(false);
            return;
        }

        const API_URL = `http://localhost:8083/api/rendezvous/${idRendezVous}`;

        // ✅ Construire le payload avec tous les champs nécessaires
        const payload = {
            idRendezVous: idRendezVous,
            patientId: patientId,
            medecinId: medecinId,
            dateRendezVous: appointmentFormData.dateRendezVous,
            heureRdv: appointmentFormData.heureRdv,
            motif: appointmentFormData.motif || '',
            status: appointmentFormData.status || 'PLANIFIE',
            typeRendezVous: appointmentFormData.typeRendezVous || 'CONSULTATION',
            notes: appointmentFormData.notes || ''
        };

        console.log('📤 Payload final envoyé:', payload);
        console.log('🌐 URL appelée:', API_URL);

        try {
            const res = await fetch(API_URL, {
                method: 'PUT',
                headers: getHeaders(),
                body: JSON.stringify(payload),
            });

            console.log('📥 Réponse status:', res.status);

            if (!res.ok) {
                const errorText = await res.text();
                console.error('❌ Erreur backend:', errorText);
                throw new Error(`Échec de la modification (Statut: ${res.status}). ${errorText.substring(0, 100)}`);
            }

            const result = await res.json();
            console.log('✅ Réponse backend:', result);

            setSuccess('Rendez-vous modifié avec succès !');
            closeAppointmentModal();
            await fetchRendezvous();
            setTimeout(() => setSuccess(null), 3000);

        } catch (e) {
            console.error("❌ Erreur complète de modification:", e);
            setError(e.message || 'Impossible de modifier le rendez-vous');
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };

    const handleReactivatePatient = async (id) => {
        setLoading(true);
        try {
            const res = await fetch(`${API_BASE_URL}/${id}/reactivate`, { method: 'PATCH', headers: getHeaders() });
            if (!res.ok) throw new Error((await res.text()) || 'Erreur réactivation');

            setSuccess('Patient réactivé avec succès !');
            await fetchPatients(); await fetchStatistics();
            setTimeout(() => setSuccess(null), 3000);
        } catch (e) {
            setError(e.message);
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };

    const openEditModal = (p) => {
        setSelectedPatient(fromApi(p));
        setShowEditModal(true);
    };

    // --- MÉTHODE COMPLÈTE CORRIGÉE DANS dashgemini.txt ---

    const getFilteredRendezvous = () => {
        // 1. Initialisation de la liste filtrée
        // Assurez-vous d'utiliser une copie de 'rendezvous' (qui doit être dans l'état du composant)
        let filtered = rendezvous || [];

        // 1. Filtrer par patient ou médecin sélectionné
        if (filterType === 'patient' && selectedFilterPatient && selectedFilterPatient !== 'tous') {
            // ✅ CORRECTION ROBUSTE: Convertir en chaîne ET supprimer les espaces blancs (trim)
            filtered = filtered.filter(r =>
                String(r.patientId || '').trim() === String(selectedFilterPatient || '').trim()
            );
        }

        if (filterType === 'medecin' && selectedFilterMedecin && selectedFilterMedecin !== 'tous') {
            // ✅ CORRECTION ROBUSTE: Convertir en chaîne ET supprimer les espaces blancs (trim)
            filtered = filtered.filter(r =>
                String(r.medecinId || '').trim() === String(selectedFilterMedecin || '').trim()
            );
        }

        // 3. Filtrer par statut (Exemple basé sur une variable d'état 'filterStatus')
        if (filterStatus && filterStatus !== 'tous') {
            filtered = filtered.filter(r => r.status === filterStatus);
        }

        // 4. Filtrer par terme de recherche (Exemple basé sur une variable d'état 'searchTerm')
        if (searchTerm) {
            const lowerCaseSearchTerm = searchTerm.toLowerCase();
            filtered = filtered.filter(r =>
                // Vous devez avoir des fonctions ou des données pour obtenir les noms complets ici
                // Ex. : Rechercher dans le nom du patient, le nom du médecin, ou les notes
                (getPatientName(r.patientId)?.toLowerCase().includes(lowerCaseSearchTerm)) ||
                (getMedecinName(r.medecinId)?.toLowerCase().includes(lowerCaseSearchTerm))
            );
        }

        // 5. Retourner la liste filtrée
        return filtered;
    };

    // ============ HANDLERS MÉDECINS ============

    const toMedecinApi = (m, isUpdate = false) => {
        const payload = {
            firstName: m.firstName?.trim() || null,
            lastName: m.lastName?.trim() || null,
            dateOfBirth: m.dateOfBirth ? m.dateOfBirth.split('T')[0] : null,
            gender: m.gender || null,
            phoneNumber: m.phoneNumber?.replace(/[\s-]/g, '').trim() || null,
            professionalEmail: m.professionalEmail?.trim() || null,
            registrationNumber: m.registrationNumber?.trim() || null,
            specialization: m.specialization?.trim() || null,
        };

        // N'inclure l'ID que pour les mises à jour
        if (isUpdate && m.id) {
            payload.id = m.id;
        }

        // Enlever les valeurs null pour la création (le backend les validera)
        return Object.fromEntries(
            Object.entries(payload).filter(([_, v]) => v !== null && v !== '')
        );
    };

    const handleAddMedecin = async () => {
        // Validation de tous les champs obligatoires
        if (!newMedecin.firstName || !newMedecin.lastName || !newMedecin.professionalEmail ||
            !newMedecin.phoneNumber || !newMedecin.specialization || !newMedecin.dateOfBirth ||
            !newMedecin.registrationNumber) {
            setError('Veuillez remplir tous les champs obligatoires');
            return;
        }

        setLoading(true);
        setError(null);
        try {
            const payload = toMedecinApi(newMedecin);
            console.log('Payload envoyé:', payload);

            const res = await fetch(API_MEDECIN_URL, {
                method: 'POST',
                headers: getHeaders(),
                body: JSON.stringify(payload)
            });

            if (!res.ok) {
                const errorText = await res.text();
                console.error('Erreur backend:', errorText);
                throw new Error(errorText || `Erreur ${res.status}`);
            }

            setSuccess('Médecin créé avec succès !');
            setNewMedecin({
                firstName: '', lastName: '', dateOfBirth: '', gender: 'MALE',
                phoneNumber: '', professionalEmail: '', registrationNumber: '', specialization: ''
            });
            setActiveMenu('doctors-list');
            await fetchMedecins();
            setTimeout(() => setSuccess(null), 3000);
        } catch (e) {
            console.error('Erreur complète:', e);
            setError(e.message || 'Échec création médecin');
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };

    const handleEditMedecin = async () => {
        // Validation de tous les champs obligatoires
        if (!selectedMedecin.firstName || !selectedMedecin.lastName ||
            !selectedMedecin.professionalEmail || !selectedMedecin.phoneNumber ||
            !selectedMedecin.specialization || !selectedMedecin.dateOfBirth ||
            !selectedMedecin.registrationNumber) {
            setError('Veuillez remplir tous les champs obligatoires');
            return;
        }

        // Validation du format du téléphone
        const phoneRegex = /^[0-9]{10,15}$/;
        if (!phoneRegex.test(selectedMedecin.phoneNumber)) {
            setError('Le numéro de téléphone doit contenir entre 10 et 15 chiffres');
            return;
        }

        setLoading(true);
        try {
            const payload = toMedecinApi(selectedMedecin);
            payload.id = selectedMedecin.id;
            console.log('Payload modification:', payload);

            const res = await fetch(`${API_MEDECIN_URL}/${selectedMedecin.id}`, {
                method: 'PUT',
                headers: getHeaders(),
                body: JSON.stringify(payload)
            });

            if (!res.ok) {
                const errorText = await res.text();
                console.error('Erreur backend:', errorText);
                throw new Error(errorText || 'Erreur modification');
            }

            setSuccess('Médecin modifié avec succès !');
            setShowEditMedecinModal(false);
            setSelectedMedecin(null);
            await fetchMedecins();
            setTimeout(() => setSuccess(null), 3000);
        } catch (e) {
            console.error('Erreur complète:', e);
            setError(e.message);
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };

    const handleDeleteMedecin = async (id) => {
        if (!window.confirm('Êtes-vous sûr de vouloir désactiver ce médecin ?')) return;
        setLoading(true);
        try {
            const res = await fetch(`${API_MEDECIN_URL}/${id}`, {
                method: 'DELETE',
                headers: getHeaders()
            });
            if (!res.ok) throw new Error((await res.text()) || 'Erreur désactivation');

            setSuccess('Médecin désactivé avec succès !');
            await fetchMedecins();
            setTimeout(() => setSuccess(null), 3000);
        } catch (e) {
            setError(e.message);
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };

    const handleReactivateMedecin = async (id) => {
        setLoading(true);
        try {
            const res = await fetch(`${API_MEDECIN_URL}/${id}/reactivate`, {
                method: 'PATCH',
                headers: getHeaders()
            });
            if (!res.ok) throw new Error((await res.text()) || 'Erreur réactivation');

            setSuccess('Médecin réactivé avec succès !');
            await fetchMedecins();
            setTimeout(() => setSuccess(null), 3000);
        } catch (e) {
            setError(e.message);
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };

    const openEditMedecinModal = (m) => {
        setSelectedMedecin(m);
        setShowEditMedecinModal(true);
    };

    const handleSearchMedecins = async (term) => {
        setSearchTermMedecins(term);
        if (!term.trim()) {
            fetchMedecins();
            return;
        }

        setLoading(true);
        setError(null);
        try {
            // Vérifiez d'abord si votre backend a un endpoint de recherche pour les médecins
            const url = `${API_MEDECIN_URL}/search?q=${encodeURIComponent(term)}&page=0&size=20`;
            console.log('🔍 Recherche médecins URL:', url);

            const res = await fetch(url, { headers: getHeaders() });

            if (res.status === 401) {
                setError('Session expirée. Veuillez vous reconnecter.');
                handleLogout();
                return;
            }

            if (!res.ok) {
                // Si l'endpoint de recherche n'existe pas, faites une recherche côté client
                console.log('Endpoint recherche non disponible, recherche côté client');
                await fetchMedecins(); // Charge tous les médecins d'abord
                // Puis filtrez côté client
                const filtered = medecins.filter(m =>
                    m.firstName?.toLowerCase().includes(term.toLowerCase()) ||
                    m.lastName?.toLowerCase().includes(term.toLowerCase()) ||
                    m.professionalEmail?.toLowerCase().includes(term.toLowerCase()) ||
                    m.specialization?.toLowerCase().includes(term.toLowerCase()) ||
                    m.registrationNumber?.toLowerCase().includes(term.toLowerCase())
                );
                setMedecins(filtered);
                return;
            }

            const data = await res.json();
            console.log('✅ Résultats recherche médecins:', data);

            const rawMedecins = Array.isArray(data) ? data : (data.content || []);
            setMedecins(rawMedecins.map(fromMedecinApi));

        } catch (e) {
            console.error('Erreur recherche médecins:', e);
            // En cas d'erreur, fallback vers la recherche côté client
            const filtered = medecins.filter(m =>
                m.firstName?.toLowerCase().includes(term.toLowerCase()) ||
                m.lastName?.toLowerCase().includes(term.toLowerCase()) ||
                m.professionalEmail?.toLowerCase().includes(term.toLowerCase()) ||
                m.specialization?.toLowerCase().includes(term.toLowerCase()) ||
                m.registrationNumber?.toLowerCase().includes(term.toLowerCase())
            );
            setMedecins(filtered);
        } finally {
            setLoading(false);
        }
    };

    const handleAddFacture = async () => {
        console.log('🔵 Début création facture');
        console.log('📋 Données:', newFacture);

        // Validation
        if (!newFacture.patientId || !newFacture.medecinId || !newFacture.rendezVousId || !newFacture.amount) {
            setError('Veuillez remplir tous les champs obligatoires');
            return;
        }

        // Validation du montant
        if (parseFloat(newFacture.amount) <= 0) {
            setError('Le montant doit être supérieur à 0');
            return;
        }

        setLoading(true);
        setError(null);

        try {
            const payload = {
                patientId: parseInt(newFacture.patientId),
                medecinId: parseInt(newFacture.medecinId),
                rendezVousId: parseInt(newFacture.rendezVousId),
                amount: parseFloat(newFacture.amount),
                description: newFacture.description || '',
                status: newFacture.status,
                paymentMode: newFacture.paymentMode
            };

            console.log('📤 Payload envoyé:', payload);

            const res = await fetch(API_BILLING_URL, {
                method: 'POST',
                headers: getHeaders(),
                body: JSON.stringify(payload)
            });

            console.log('📥 Statut réponse:', res.status);

            if (!res.ok) {
                const errorText = await res.text();
                console.error('❌ Erreur backend:', errorText);
                throw new Error(errorText || `Erreur ${res.status}`);
            }

            const result = await res.json();
            console.log('✅ Facture créée:', result);

            setSuccess('Facture créée avec succès !');

            // Réinitialiser le formulaire
            setNewFacture({
                patientId: '', medecinId: '', rendezVousId: '', amount: '', description: '',
                status: 'UNPAID', paymentMode: 'CASH'
            });
            setFilteredRendezvousByPatientAndMedecin([]);

            // Rediriger vers la liste (quand vous l'aurez implémentée)
            setTimeout(() => {
                setSuccess(null);
                // setActiveMenu('invoices-list'); // Décommentez quand la liste sera prête
            }, 2000);

        } catch (e) {
            console.error('🔥 Erreur création facture:', e);
            setError(e.message || 'Échec création facture');
            setTimeout(() => setError(null), 5000);
        } finally {
            setLoading(false);
        }
    };
    const renderDashboard = () => {
        // Configuration des cartes statistiques avec vraies données
        const statsCards = [
            {
                title: "Total Patients",
                value: patientStatistics?.totalPatients ?? 0,
                trend: patientStatistics?.newThisMonth
                    ? `+${patientStatistics.newThisMonth} ce mois`
                    : "Chargement...",
                icon: Users,
                gradient: "from-blue-500 to-blue-600",
                IconComponent: Users,
                trendIcon: TrendingUp
            },
            {
                title: "Médecins Actifs",
                value: doctorStatistics?.activeDoctors ?? 0,
                trend: doctorStatistics?.newThisMonth
                    ? `+${doctorStatistics.newThisMonth} ce mois`
                    : `${doctorStatistics?.totalDoctors ?? 0} total`,
                icon: Stethoscope,
                gradient: "from-green-500 to-green-600",
                IconComponent: Stethoscope,
                trendIcon: CheckCircle
            },
            {
                title: "RDV Aujourd'hui",
                value: appointmentStatistics?.todayAppointments ?? 0,
                trend: appointmentStatistics?.waitingCount
                    ? `${appointmentStatistics.waitingCount} en attente`
                    : "Chargement...",
                icon: Calendar,
                gradient: "from-purple-500 to-purple-600",
                IconComponent: Calendar,
                trendIcon: Clock
            },
            {
                title: "Revenus du Mois",
                value: billingStatistics?.revenueThisMonth
                    ? `${(billingStatistics.revenueThisMonth / 1000).toFixed(1)}K`
                    : "0K",
                trend: billingStatistics?.growthRate
                    ? `${billingStatistics.growthRate > 0 ? '+' : ''}${billingStatistics.growthRate.toFixed(1)}% vs dernier`
                    : "Chargement...",
                icon: DollarSign,
                gradient: "from-orange-500 to-orange-600",
                IconComponent: DollarSign,
                trendIcon: billingStatistics?.growthRate >= 0 ? TrendingUp : TrendingDown
            }
        ];

        // Statistiques rapides avec vraies données
        const quickStats = [
            {
                label: "Nouveaux Patients",
                value: patientStatistics?.newThisMonth ?? 0,
                icon: Users,
                bgColor: "bg-blue-100",
                iconColor: "text-blue-600",
                trend: patientStatistics?.growthRate
                    ? `${patientStatistics.growthRate > 0 ? '+' : ''}${patientStatistics.growthRate.toFixed(1)}%`
                    : "0%",
                trendColor: patientStatistics?.growthRate > 0 ? "text-green-600" : "text-red-600"
            },
            {
                label: "Consultations Semaine",
                value: appointmentStatistics?.thisWeekAppointments ?? 0,
                icon: Calendar,
                bgColor: "bg-purple-100",
                iconColor: "text-purple-600",
                trend: appointmentStatistics?.completionRate
                    ? `${appointmentStatistics.completionRate.toFixed(0)}% complétées`
                    : "0%",
                trendColor: "text-green-600"
            },
            {
                label: "Factures Impayées",
                value: billingStatistics?.unpaidInvoices ?? 0,
                icon: FileText,
                bgColor: "bg-orange-100",
                iconColor: "text-orange-600",
                trend: billingStatistics?.totalUnpaid
                    ? `${billingStatistics.totalUnpaid.toFixed(0)} MAD`
                    : "0 MAD",
                trendColor: "text-orange-600"
            },
            {
                label: "Taux de Paiement",
                value: billingStatistics?.paymentRate
                    ? `${billingStatistics.paymentRate.toFixed(0)}%`
                    : "0%",
                icon: DollarSign,
                bgColor: "bg-green-100",
                iconColor: "text-green-600",
                trend: billingStatistics?.paidInvoices
                    ? `${billingStatistics.paidInvoices} payées`
                    : "0 payées",
                trendColor: "text-green-600"
            }
        ];

        return (
            <div className="space-y-6">

                {/* =========================================================
            LOADER
        ========================================================= */}
                {loadingStats && (
                    <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 flex items-center space-x-3">
                        <Loader className="w-5 h-5 text-blue-600 animate-spin" />
                        <p className="text-blue-800">Chargement des statistiques...</p>
                    </div>
                )}


                {/* =========================================================
            STAT CARDS (Haut du dashboard)
        ========================================================= */}
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
                    {statsCards.map((card, index) => (
                        <div
                            key={index}
                            className={`bg-gradient-to-br ${card.gradient} rounded-xl shadow-lg p-6 text-white transform hover:scale-105 transition-transform cursor-pointer`}
                        >
                            <div className="flex items-center justify-between">
                                <div>
                                    <p className="text-white/80 text-sm font-medium uppercase tracking-wide">
                                        {card.title}
                                    </p>
                                    <p className="text-4xl font-bold mt-2">{card.value}</p>

                                    <div className="flex items-center mt-2 text-white/90">
                                        <card.trendIcon className="w-4 h-4 mr-1" />
                                        <span className="text-sm">{card.trend}</span>
                                    </div>
                                </div>

                                <div className="bg-white/20 p-4 rounded-xl backdrop-blur-sm">
                                    <card.IconComponent className="w-8 h-8" />
                                </div>
                            </div>
                        </div>
                    ))}
                </div>


                {/* =========================================================
            STATISTIQUES RDV + FACTURATION + GRAPHIQUES
        ========================================================= */}
                <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">

                    {/* GRAPHIQUES + BLOC INFORMATIONS */}
                    <div className="lg:col-span-2 space-y-6">

                        {/* =========================
                    RDV PAR STATUT
                ========================= */}
                        {appointmentStatistics?.appointmentsByStatus && (
                            <div className="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                                <h3 className="text-lg font-bold text-gray-800 mb-4 flex items-center">
                                    <Calendar className="w-5 h-5 mr-2 text-purple-600" />
                                    Rendez-vous par Statut
                                </h3>

                                <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                                    {Object.entries(appointmentStatistics.appointmentsByStatus).map(([status, count]) => {
                                        const statusInfo = {
                                            PLANIFIE: { label: 'Planifiés', color: 'bg-blue-50 border-blue-200 text-blue-800' },
                                            CONFIRME: { label: 'Confirmés', color: 'bg-green-50 border-green-200 text-green-800' },
                                            ANNULE: { label: 'Annulés', color: 'bg-red-50 border-red-200 text-red-800' },
                                            TERMINE: { label: 'Terminés', color: 'bg-gray-50 border-gray-200 text-gray-800' }
                                        };

                                        const info = statusInfo[status] || { label: status, color: 'bg-gray-50 border-gray-200 text-gray-800' };

                                        return (
                                            <div key={status} className={`text-center p-4 rounded-lg border ${info.color}`}>
                                                <p className="text-3xl font-bold">{count}</p>
                                                <p className="text-xs mt-1 font-medium">{info.label}</p>
                                            </div>
                                        );
                                    })}
                                </div>
                            </div>
                        )}

                        {/* =========================
                    FACTURATION
                ========================= */}
                        {billingStatistics && (
                            <div className="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                                <h3 className="text-lg font-bold text-gray-800 mb-4 flex items-center">
                                    <DollarSign className="w-5 h-5 mr-2 text-green-600" />
                                    Aperçu Facturation
                                </h3>

                                {/* Total payé / impayé */}
                                <div className="grid grid-cols-2 gap-4 mb-4">
                                    <div className="p-4 bg-green-50 rounded-lg border border-green-200">
                                        <p className="text-sm text-gray-600 mb-1">Total Payé</p>
                                        <p className="text-2xl font-bold text-green-600">
                                            {billingStatistics.totalPaid?.toFixed(2) ?? '0.00'} MAD
                                        </p>
                                        <p className="text-xs text-green-700 mt-1">
                                            {billingStatistics.paidInvoices ?? 0} factures
                                        </p>
                                    </div>

                                    <div className="p-4 bg-red-50 rounded-lg border border-red-200">
                                        <p className="text-sm text-gray-600 mb-1">Total Impayé</p>
                                        <p className="text-2xl font-bold text-red-600">
                                            {billingStatistics.totalUnpaid?.toFixed(2) ?? '0.00'} MAD
                                        </p>
                                        <p className="text-xs text-red-700 mt-1">
                                            {billingStatistics.unpaidInvoices ?? 0} factures
                                        </p>
                                    </div>
                                </div>

                                {/* Revenus période */}
                                <div className="grid grid-cols-3 gap-3">
                                    <div className="bg-gradient-to-br from-blue-50 to-blue-100 p-3 rounded-lg text-center">
                                        <p className="text-xs text-gray-600 mb-1">Aujourd'hui</p>
                                        <p className="text-lg font-bold text-blue-700">
                                            {billingStatistics.revenueToday?.toFixed(0) ?? '0'} MAD
                                        </p>
                                    </div>

                                    <div className="bg-gradient-to-br from-purple-50 to-purple-100 p-3 rounded-lg text-center">
                                        <p className="text-xs text-gray-600 mb-1">Cette Semaine</p>
                                        <p className="text-lg font-bold text-purple-700">
                                            {billingStatistics.revenueThisWeek?.toFixed(0) ?? '0'} MAD
                                        </p>
                                    </div>

                                    <div className="bg-gradient-to-br from-orange-50 to-orange-100 p-3 rounded-lg text-center">
                                        <p className="text-xs text-gray-600 mb-1">Ce Mois</p>
                                        <p className="text-lg font-bold text-orange-700">
                                            {billingStatistics.revenueThisMonth?.toFixed(0) ?? '0'} MAD
                                        </p>
                                    </div>
                                </div>
                            </div>
                        )}
                    </div>
                </div>


                {/* =========================================================
            STATISTIQUES PATIENTS / MEDECINS
        ========================================================= */}
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">

                    {/* PATIENTS */}
                    {patientStatistics && (
                        <div className="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                            <h3 className="text-lg font-bold text-gray-800 mb-4 flex items-center">
                                <Users className="w-5 h-5 mr-2 text-blue-600" />
                                Statistiques Patients
                            </h3>

                            <div className="space-y-3">
                                <div className="flex justify-between items-center p-3 bg-blue-50 rounded-lg">
                                    <span className="text-sm text-gray-600">Patients Actifs</span>
                                    <span className="font-bold text-blue-700">{patientStatistics.activePatients ?? 0}</span>
                                </div>

                                <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                                    <span className="text-sm text-gray-600">Patients Inactifs</span>
                                    <span className="font-bold text-gray-700">{patientStatistics.inactivePatients ?? 0}</span>
                                </div>

                                <div className="flex justify-between items-center p-3 bg-green-50 rounded-lg">
                                    <span className="text-sm text-gray-600">Nouveaux Cette Semaine</span>
                                    <span className="font-bold text-green-700">{patientStatistics.newThisWeek ?? 0}</span>
                                </div>

                                <div className="flex justify-between items-center p-3 bg-purple-50 rounded-lg">
                                    <span className="text-sm text-gray-600">Âge Moyen</span>
                                    <span className="font-bold text-purple-700">{patientStatistics.averageAge ?? 0} ans</span>
                                </div>

                                {/* Hommes/Femmes */}
                                <div className="grid grid-cols-2 gap-3 mt-3">
                                    <div className="p-3 bg-blue-100 rounded-lg text-center">
                                        <p className="text-xs text-gray-600">Hommes</p>
                                        <p className="text-xl font-bold text-blue-700">{patientStatistics.maleCount ?? 0}</p>
                                    </div>
                                    <div className="p-3 bg-pink-100 rounded-lg text-center">
                                        <p className="text-xs text-gray-600">Femmes</p>
                                        <p className="text-xl font-bold text-pink-700">{patientStatistics.femaleCount ?? 0}</p>
                                    </div>
                                </div>
                            </div>
                        </div>
                    )}

                    {/* MÉDECINS */}
                    {doctorStatistics && (
                        <div className="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                            <h3 className="text-lg font-bold text-gray-800 mb-4 flex items-center">
                                <Stethoscope className="w-5 h-5 mr-2 text-green-600" />
                                Statistiques Médecins
                            </h3>

                            <div className="space-y-3">
                                <div className="flex justify-between items-center p-3 bg-green-50 rounded-lg">
                                    <span className="text-sm text-gray-600">Médecins Actifs</span>
                                    <span className="font-bold text-green-700">{doctorStatistics.activeDoctors ?? 0}</span>
                                </div>

                                <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                                    <span className="text-sm text-gray-600">Médecins Inactifs</span>
                                    <span className="font-bold text-gray-700">{doctorStatistics.inactiveDoctors ?? 0}</span>
                                </div>

                                <div className="flex justify-between items-center p-3 bg-blue-50 rounded-lg">
                                    <span className="text-sm text-gray-600">Nouveaux Ce Mois</span>
                                    <span className="font-bold text-blue-700">{doctorStatistics.newThisMonth ?? 0}</span>
                                </div>

                                <div className="flex justify-between items-center p-3 bg-purple-50 rounded-lg">
                                    <span className="text-sm text-gray-600">Âge Moyen</span>
                                    <span className="font-bold text-purple-700">{doctorStatistics.averageAge ?? 0} ans</span>
                                </div>

                                {/* SPÉCIALISATIONS */}
                                {doctorStatistics.doctorsBySpecialization &&
                                    Object.keys(doctorStatistics.doctorsBySpecialization).length > 0 && (
                                        <div className="mt-4 pt-4 border-t border-gray-200">
                                            <p className="text-sm font-semibold text-gray-700 mb-3">Par Spécialité</p>

                                            <div className="space-y-2">
                                                {Object.entries(doctorStatistics.doctorsBySpecialization)
                                                    .slice(0, 5)
                                                    .map(([spec, count]) => (
                                                        <div key={spec} className="flex justify-between items-center">
                                                            <span className="text-xs text-gray-600 truncate">{spec}</span>
                                                            <span className="text-sm font-bold text-gray-800 bg-gray-100 px-2 py-1 rounded">
                                                        {count}
                                                    </span>
                                                        </div>
                                                    ))}
                                            </div>
                                        </div>
                                    )}
                            </div>
                        </div>
                    )}
                </div>


                {/* =========================================================
            PATIENTS RÉCENTS + RDV D'AUJOURD'HUI
        ========================================================= */}
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">

                    {/* PATIENTS RECENTS */}
                    <div className="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                        <div className="flex items-center justify-between mb-6">
                            <h3 className="text-lg font-semibold text-gray-800 flex items-center">
                                <Users className="w-5 h-5 mr-2 text-blue-600" />
                                Patients Récents
                            </h3>

                            <button
                                onClick={() => setActiveMenu('patients-list')}
                                className="text-blue-600 hover:text-blue-700 text-sm font-medium flex items-center space-x-1"
                            >
                                <span>Voir tout</span>
                                <ChevronRight className="w-4 h-4" />
                            </button>
                        </div>

                        <div className="space-y-3">
                            {patients.slice(0, 5).map(p => (
                                <div
                                    key={p.id}
                                    className="flex items-center justify-between p-3 bg-gradient-to-r from-blue-50 to-transparent rounded-lg hover:from-blue-100 transition-colors cursor-pointer"
                                    onClick={() => openEditModal(p)}
                                >
                                    <div className="flex items-center space-x-3">
                                        <div className="w-12 h-12 bg-gradient-to-br from-blue-500 to-blue-600 rounded-full flex items-center justify-center text-white font-bold text-sm shadow-md">
                                            {p.firstName?.charAt(0)}{p.lastName?.charAt(0)}
                                        </div>

                                        <div>
                                            <p className="font-semibold text-gray-800">{p.firstName} {p.lastName}</p>
                                            <p className="text-xs text-gray-500">{p.email}</p>
                                        </div>
                                    </div>

                                    <span className="text-xs text-gray-500 bg-gray-100 px-2 py-1 rounded-full">
                                {formatDate(p.registrationDate)}
                            </span>
                                </div>
                            ))}
                        </div>
                    </div>


                    {/* RDV DU JOUR */}
                    <div className="bg-white rounded-xl shadow-md p-6 border border-gray-100">
                        <div className="flex items-center justify-between mb-6">
                            <h3 className="text-lg font-semibold text-gray-800 flex items-center">
                                <Calendar className="w-5 h-5 mr-2 text-purple-600" />
                                Rendez-vous d'Aujourd'hui
                            </h3>

                            <button
                                onClick={() => setActiveMenu('appointments-list')}
                                className="text-purple-600 hover:text-purple-700 text-sm font-medium flex items-center space-x-1"
                            >
                                <span>Voir tout</span>
                                <ChevronRight className="w-4 h-4" />
                            </button>
                        </div>

                        <div className="space-y-3">
                            {rendezvous
                                .filter(r => {
                                    const today = new Date().toISOString().split('T')[0];
                                    const rdvDate = r.dateRendezVous?.split('T')[0];
                                    return rdvDate === today;
                                })
                                .slice(0, 5)
                                .map(r => {
                                    const patient = patients.find(p => p.id === r.patientId) || {};
                                    const medecin = medecins.find(m => m.id === r.medecinId) || {};

                                    const statusColors = {
                                        CONFIRME: 'bg-green-500',
                                        PLANIFIE: 'bg-blue-500',
                                        ANNULE: 'bg-red-500',
                                        TERMINE: 'bg-gray-500'
                                    };

                                    return (
                                        <div
                                            key={r.idRendezVous || r.id}
                                            className="flex items-center justify-between p-3 bg-gradient-to-r from-gray-50 to-transparent rounded-lg hover:from-gray-100 transition-colors border border-gray-100 cursor-pointer"
                                            onClick={() => openEditAppointmentModal(r)}
                                        >
                                            <div className="flex items-center space-x-3">
                                                <div className={`w-2 h-2 rounded-full ${statusColors[r.status] || 'bg-gray-400'}`} />

                                                <div>
                                                    <p className="font-semibold text-gray-800 text-sm">
                                                        {patient.firstName} {patient.lastName}
                                                    </p>
                                                    <p className="text-xs text-gray-500">
                                                        Dr. {medecin.firstName} {medecin.lastName} • {r.typeRendezVous || 'Consultation'}
                                                    </p>
                                                </div>
                                            </div>

                                            <span className="text-sm font-semibold text-purple-600 bg-purple-50 px-3 py-1 rounded-full">
                                        {r.heureRdv || r.heureRendezVous || 'N/A'}
                                    </span>
                                        </div>
                                    );
                                })}

                            {/* Aucun RDV */}
                            {rendezvous.filter(r => {
                                const today = new Date().toISOString().split('T')[0];
                                const rdvDate = r.dateRendezVous?.split('T')[0];
                                return rdvDate === today;
                            }).length === 0 && (
                                <div className="text-center py-8">
                                    <Calendar className="w-12 h-12 text-gray-300 mx-auto mb-3" />
                                    <p className="text-gray-500">Aucun rendez-vous aujourd'hui</p>

                                    <button
                                        onClick={() => setActiveMenu('add-appointment')}
                                        className="mt-3 text-purple-600 hover:text-purple-700 text-sm font-medium"
                                    >
                                        Créer un rendez-vous →
                                    </button>
                                </div>
                            )}
                        </div>
                    </div>
                </div>


                {/* =========================================================
            ACTIONS RAPIDES
        ========================================================= */}
                <div className="bg-gradient-to-r from-blue-600 to-purple-600 rounded-xl shadow-lg p-6 text-white">
                    <h3 className="text-xl font-bold mb-4">Actions Rapides</h3>

                    <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                        <button
                            onClick={() => setActiveMenu('add-patient')}
                            className="bg-white/20 hover:bg-white/30 backdrop-blur-sm p-4 rounded-lg transition-all flex flex-col items-center space-y-2"
                        >
                            <UserPlus className="w-6 h-6" />
                            <span className="text-sm font-medium">Nouveau Patient</span>
                        </button>

                        <button
                            onClick={() => setActiveMenu('add-doctor')}
                            className="bg-white/20 hover:bg-white/30 backdrop-blur-sm p-4 rounded-lg transition-all flex flex-col items-center space-y-2"
                        >
                            <Stethoscope className="w-6 h-6" />
                            <span className="text-sm font-medium">Nouveau Médecin</span>
                        </button>

                        <button
                            onClick={() => setActiveMenu('add-appointment')}
                            className="bg-white/20 hover:bg-white/30 backdrop-blur-sm p-4 rounded-lg transition-all flex flex-col items-center space-y-2"
                        >
                            <Calendar className="w-6 h-6" />
                            <span className="text-sm font-medium">Nouveau RDV</span>
                        </button>

                        <button
                            onClick={() => setActiveMenu('add-invoice')}
                            className="bg-white/20 hover:bg-white/30 backdrop-blur-sm p-4 rounded-lg transition-all flex flex-col items-center space-y-2"
                        >
                            <DollarSign className="w-6 h-6" />
                            <span className="text-sm font-medium">Nouvelle Facture</span>
                        </button>
                    </div>
                </div>

            </div>
        );

    };
    const renderPatientsList = () => (
        <div className="bg-white rounded-xl shadow-md border border-gray-100">
            <div className="p-6 border-b border-gray-200">
                <div className="flex items-center justify-between mb-4">
                    <h2 className="text-xl font-bold text-gray-800">Liste des Patients</h2>
                    <button onClick={() => setActiveMenu('add-patient')}
                            className="bg-blue-600 text-white px-5 py-2.5 rounded-lg hover:bg-blue-700 flex items-center space-x-2 shadow-md transition-all">
                        <UserPlus className="w-4 h-4" />
                        <span className="font-medium">Ajouter Patient</span>
                    </button>
                </div>
                <div className="relative">
                    <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
                    <input
                        type="text" placeholder="Rechercher par nom, email, téléphone ou CIN..."
                        value={searchTerm} onChange={(e) => handleSearch(e.target.value)}
                        className="w-full pl-10 pr-4 py-2.5 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    />
                </div>
            </div>

            <div className="overflow-x-auto">
                <table className="w-full">
                    <thead className="bg-gradient-to-r from-gray-50 to-gray-100">
                    <tr>
                        {['Patient', 'CIN', 'Contact', 'Âge', 'Genre', 'Groupe Sanguin', 'Statut', 'Actions'].map(h => (
                            <th key={h} className="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase">{h}</th>
                        ))}
                    </tr>
                    </thead>
                    <tbody className="divide-y divide-gray-200">
                    {loading ? (
                        <tr>
                            <td colSpan="8" className="px-6 py-12 text-center">
                                <Loader className="w-8 h-8 text-blue-600 animate-spin mx-auto" />
                                <p className="text-gray-500 mt-2">Chargement...</p>
                            </td>
                        </tr>
                    ) : patients.map(p => (
                        <tr key={p.id} className="hover:bg-blue-50 transition-colors">
                            <td className="px-6 py-4">
                                <div className="flex items-center space-x-3">
                                    <div className="w-10 h-10 bg-blue-600 rounded-full flex items-center justify-center text-white text-sm font-bold shadow-md">
                                        {p.firstName?.charAt(0)}{p.lastName?.charAt(0)}
                                    </div>
                                    <div>
                                        <p className="font-semibold text-gray-800">{p.firstName} {p.lastName}</p>
                                        <p className="text-sm text-gray-500">{p.address}</p>
                                    </div>
                                </div>
                            </td>
                            <td className="px-6 py-4">
                                <span className="bg-blue-100 text-blue-800 px-3 py-1 rounded-full text-sm font-medium">{p.cin || 'N/A'}</span>
                            </td>
                            <td className="px-6 py-4">
                                <p className="text-gray-800">{p.email}</p>
                                <p className="text-sm text-gray-500">{p.phoneNumber}</p>
                            </td>
                            <td className="px-6 py-4 text-gray-700 font-medium">{calculateAge(p.dateOfBirth)} ans</td>
                            <td className="px-6 py-4">
                                <span className="text-gray-700">
                                    {p.gender === 'MALE' ? 'Homme' : p.gender === 'FEMALE' ? 'Femme' : 'Autre'}
                                </span>
                            </td>
                            <td className="px-6 py-4"><span className="bg-red-100 text-red-800 px-3 py-1 rounded-full text-sm font-medium">{formatBloodType(p.bloodType)}</span></td>
                            <td className="px-6 py-4">
                                <span className={`px-3 py-1 text-xs font-semibold rounded-full ${p.isActive ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'}`}>
                                  {p.isActive ? 'Actif' : 'Inactif'}
                                </span>
                            </td>
                            <td className="px-6 py-4">
                                <div className="flex space-x-2">
                                    <button onClick={() => openEditModal(p)} className="text-blue-600 hover:text-blue-800 p-2 hover:bg-blue-50 rounded-lg transition-colors" title="Modifier">
                                        <Edit className="w-5 h-5" />
                                    </button>
                                    {p.isActive ? (
                                        <button onClick={() => handleDeletePatient(p.id)} className="text-red-600 hover:text-red-800 p-2 hover:bg-red-50 rounded-lg transition-colors" title="Désactiver">
                                            <Trash2 className="w-5 h-5" />
                                        </button>
                                    ) : (
                                        <button onClick={() => handleReactivatePatient(p.id)} className="text-green-600 hover:text-green-800 p-2 hover:bg-green-50 rounded-lg transition-colors" title="Réactiver">
                                            <CheckCircle className="w-5 h-5" />
                                        </button>
                                    )}
                                </div>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>

            {!loading && patients.length === 0 && (
                <div className="p-12 text-center">
                    <Users className="w-16 h-16 text-gray-300 mx-auto mb-4" />
                    <p className="text-gray-500 text-lg">Aucun patient trouvé</p>
                </div>
            )}

            {totalPages > 1 && (
                <div className="p-6 border-t border-gray-200 flex items-center justify-between">
                    <button
                        onClick={() => setCurrentPage(Math.max(0, currentPage - 1))}
                        disabled={currentPage === 0}
                        className="px-4 py-2 bg-blue-600 text-white rounded-lg disabled:bg-gray-300 disabled:cursor-not-allowed hover:bg-blue-700">
                        Précédent
                    </button>
                    <span className="text-gray-600">Page {currentPage + 1} sur {totalPages}</span>
                    <button
                        onClick={() => setCurrentPage(Math.min(totalPages - 1, currentPage + 1))}
                        disabled={currentPage >= totalPages - 1}
                        className="px-4 py-2 bg-blue-600 text-white rounded-lg disabled:bg-gray-300 disabled:cursor-not-allowed hover:bg-blue-700">
                        Suivant
                    </button>
                </div>
            )}
        </div>
    );

    const renderAddPatientForm = () => (
        <div className="bg-white rounded-xl shadow-md p-8 border border-gray-100">
            <h2 className="text-2xl font-bold text-gray-800 mb-6">Ajouter un Nouveau Patient</h2>
            <div className="space-y-6">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                    {[
                        { label: 'Prénom *', key: 'firstName', type: 'text', placeholder: 'Ex: Ahmed' },
                        { label: 'Nom *', key: 'lastName', type: 'text', placeholder: 'Ex: Benali' },
                        { label: 'CIN *', key: 'cin', type: 'text', placeholder: 'Ex: AB123456' },
                        { label: 'Date de Naissance', key: 'dateOfBirth', type: 'date' },
                        { label: 'Email *', key: 'email', type: 'email', placeholder: 'patient@email.com' },
                        { label: 'Téléphone *', key: 'phoneNumber', type: 'tel', placeholder: '0612345678' },
                        { label: 'Adresse', key: 'address', type: 'text', placeholder: 'Ville, Pays' },
                        { label: "Contact d'Urgence", key: 'emergencyContact', type: 'tel', placeholder: '0612345678' },
                    ].map(f => (
                        <div key={f.key}>
                            <label className="block text-sm font-semibold text-gray-700 mb-2">{f.label}</label>
                            <input
                                type={f.type}
                                value={newPatient[f.key]}
                                onChange={(e) => setNewPatient({ ...newPatient, [f.key]: e.target.value })}
                                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                placeholder={f.placeholder}
                            />
                        </div>
                    ))}
                    <div>
                        <label className="block text-sm font-semibold text-gray-700 mb-2">Genre</label>
                        <select
                            value={newPatient.gender}
                            onChange={(e) => setNewPatient({ ...newPatient, gender: e.target.value })}
                            className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                        >
                            <option value="MALE">Homme</option>
                            <option value="FEMALE">Femme</option>
                        </select>
                    </div>
                    <div>
                        <label className="block text-sm font-semibold text-gray-700 mb-2">Groupe Sanguin</label>
                        <select
                            value={newPatient.bloodType}
                            onChange={(e) => setNewPatient({ ...newPatient, bloodType: e.target.value })}
                            className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                        >
                            {bloodTypes.map(t => (<option key={t} value={t}>{formatBloodType(t)}</option>))}
                        </select>
                    </div>
                </div>

                <div className="space-y-4">
                    <div>
                        <label className="block text-sm font-semibold text-gray-700 mb-2">Allergies</label>
                        <textarea
                            value={newPatient.allergies}
                            onChange={(e) => setNewPatient({ ...newPatient, allergies: e.target.value })}
                            className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                            placeholder="Liste des allergies..." rows="3" maxLength="500"
                        />
                    </div>
                    <div>
                        <label className="block text-sm font-semibold text-gray-700 mb-2">Historique Médical</label>
                        <textarea
                            value={newPatient.medicalHistory}
                            onChange={(e) => setNewPatient({ ...newPatient, medicalHistory: e.target.value })}
                            className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                            placeholder="Antécédents médicaux..." rows="4" maxLength="1000"
                        />
                    </div>
                </div>

                <div className="flex justify-end space-x-4 pt-6 border-t border-gray-200">
                    <button
                        onClick={() => {
                            setNewPatient({
                                firstName:'', lastName:'', cin:'', dateOfBirth:'', gender:'MALE',
                                email:'', phoneNumber:'', address:'', bloodType:'O-',
                                emergencyContact:'', allergies:'', medicalHistory:''
                            });
                            setActiveMenu('patients-list');
                        }}
                        className="px-6 py-3 border-2 border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-50">
                        Annuler
                    </button>
                    <button
                        onClick={handleAddPatient}
                        disabled={loading}
                        className="px-6 py-3 bg-blue-600 text-white rounded-lg font-medium hover:bg-blue-700 shadow-md disabled:opacity-50 flex items-center space-x-2">
                        {loading && <Loader className="w-4 h-4 animate-spin" />}
                        <span>Enregistrer</span>
                    </button>
                </div>
            </div>
        </div>
    );
    const renderAppointmentsList = () => {
        const filteredRdv = getFilteredRendezvous();
        const getStatusTag = (status) => {
            const lowerStatus = status ? status.toLowerCase() : 'unknown';
            switch (lowerStatus) {
                case 'confirmed':
                case 'confirmé':
                    // Vert pour confirmé
                    return <span className="inline-flex items-center px-3 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800">Confirmé</span>;
                case 'waiting':
                case 'en attente':
                    // Jaune/Orange pour en attente
                    return <span className="inline-flex items-center px-3 py-1 text-xs font-semibold rounded-full bg-yellow-100 text-yellow-800">En Attente</span>;
                case 'canceled':
                case 'annulé':
                    // Rouge pour annulé
                    return <span className="inline-flex items-center px-3 py-1 text-xs font-semibold rounded-full bg-red-100 text-red-800">Annulé</span>;
                default:
                    // Gris par défaut
                    return <span className="inline-flex items-center px-3 py-1 text-xs font-semibold rounded-full bg-gray-100 text-gray-800">{status}</span>;
            }
        };

        return (
            <div className="bg-white rounded-xl shadow-lg p-8 border border-gray-100">

                {/* Remplacer le div header existant */}
                <div className="flex items-center justify-between mb-8 pb-4 border-b border-gray-100">
                    <h3 className="text-2xl font-bold text-gray-800">Liste des Rendez-vous</h3>

                    {/* Changement de couleur de bleu à indigo */}
                    <button
                        onClick={() => setActiveMenu('add-appointment')}
                        className="bg-indigo-600 text-white px-6 py-3 rounded-xl hover:bg-indigo-700 flex items-center space-x-2 shadow-lg transition-all"
                    >
                        <Calendar className="w-5 h-5" />
                        <span className="font-semibold">Nouveau RDV</span>
                    </button>
                </div>

                {/* Filtres - Changement de p-4 à p-6 et mb-6 à mb-8 */}
                <div className="mb-8 bg-white p-6 rounded-xl border border-gray-200 shadow-sm">
                    <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                        {/* Type de filtre */}
                        <div>
                            <label className="block text-sm font-semibold text-gray-700 mb-2">
                                <Search className="w-4 h-4 inline mr-2" />
                                Filtrer par
                            </label>
                            <select
                                value={filterType}
                                onChange={(e) => {
                                    setFilterType(e.target.value);
                                    setSelectedFilterPatient('');
                                    setSelectedFilterMedecin('');
                                }}
                                className="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
                            >
                                <option value="all">Tous les rendez-vous</option>
                                <option value="patient">Par Patient</option>
                                <option value="medecin">Par Médecin</option>
                            </select>
                        </div>

                        {/* Filtre Patient */}
                        {filterType === 'patient' && (
                            <div>
                                <label className="block text-sm font-semibold text-gray-700 mb-2">
                                    <User className="w-4 h-4 inline mr-2" />
                                    Patient
                                </label>
                                <select
                                    value={selectedFilterPatient}
                                    onChange={(e) => setSelectedFilterPatient(e.target.value)}
                                    className="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
                                >
                                    <option value="">Sélectionner un patient</option>
                                    {patients.map(p => (
                                        <option key={p.id} value={p.id}>
                                            {p.firstName} {p.lastName} - {p.cin}
                                        </option>
                                    ))}
                                </select>
                            </div>
                        )}

                        {/* Filtre Médecin */}
                        {filterType === 'medecin' && (
                            <div>
                                <label className="block text-sm font-semibold text-gray-700 mb-2">
                                    <Stethoscope className="w-4 h-4 inline mr-2" />
                                    Médecin
                                </label>
                                <select
                                    value={selectedFilterMedecin}
                                    onChange={(e) => setSelectedFilterMedecin(e.target.value)}
                                    className="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
                                >
                                    <option value="">Sélectionner un médecin</option>
                                    {medecins.map(m => (
                                        <option key={m.id} value={m.id}>
                                            Dr. {m.nom} {m.prenom} - {m.specialite}
                                        </option>
                                    ))}
                                </select>
                            </div>
                        )}

                        {/* Bouton Réinitialiser */}
                        {filterType !== 'all' && (
                            <div className="flex items-end">
                                <button
                                    onClick={() => {
                                        setFilterType('all');
                                        setSelectedFilterPatient('');
                                        setSelectedFilterMedecin('');
                                    }}
                                    className="w-full px-4 py-2.5 border-2 border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 transition-colors font-medium"
                                >
                                    Réinitialiser
                                </button>
                            </div>
                        )}
                    </div>

                    {/* Résumé du filtre */}
                    {filterType !== 'all' && (selectedFilterPatient || selectedFilterMedecin) && (
                        <div className="mt-3 pt-3 border-t border-gray-200">
                            <p className="text-sm text-gray-600">
                                <strong>Filtrage actif :</strong> {filteredRdv.length} rendez-vous trouvé(s)
                                {filterType === 'patient' && selectedFilterPatient && (
                                    <span> pour {patients.find(p => p.id === parseInt(selectedFilterPatient))?.firstName} {patients.find(p => p.id === parseInt(selectedFilterPatient))?.lastName}</span>
                                )}
                                {filterType === 'medecin' && selectedFilterMedecin && (
                                    <span> avec Dr. {medecins.find(m => m.id === parseInt(selectedFilterMedecin))?.nom} {medecins.find(m => m.id === parseInt(selectedFilterMedecin))?.prenom}</span>
                                )}
                            </p>
                        </div>
                    )}
                </div>

                {/* Tableau */}
                <div className="overflow-x-auto">
                    <table className="w-full">
                        <thead className="bg-gradient-to-r from-gray-50 to-gray-100">
                        <tr>
                            {['Patient', 'Médecin', 'Date', 'Heure', 'Type', 'Statut', 'Actions'].map(h => (
                                <th key={h} className="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase">{h}</th>
                            ))}
                        </tr>
                        </thead>
                        <tbody className="divide-y divide-gray-200">
                        {loading ? (
                            <tr>
                                <td colSpan="7" className="px-6 py-12 text-center">
                                    <Loader className="w-8 h-8 text-blue-600 animate-spin mx-auto" />
                                    <p className="text-gray-500 mt-2">Chargement...</p>
                                </td>
                            </tr>
                        ) : filteredRdv.length === 0 ? (
                            <tr>
                                <td colSpan="7" className="px-6 py-12 text-center">
                                    <Users className="w-16 h-16 text-gray-300 mx-auto mb-4" />
                                    <p className="text-gray-500 text-lg">
                                        {filterType !== 'all' ? 'Aucun rendez-vous trouvé avec ce filtre' : 'Aucun rendez-vous trouvé'}
                                    </p>
                                </td>
                            </tr>
                        ) : (
                            filteredRdv.map(r => {
                                // ✅ CRITICAL FIX: Extract the correct ID
                                const rdvId = r.idRendezVous || r.id;
                                // ✅ Support both ID naming conventions
                                const patient = patients.find(p => p.id === r.patientId || p.idPatient === r.patientId) || {};
                                const medecin = medecins.find(m => m.id === r.medecinId || m.idMedecin === r.medecinId) || {};

                                // Debug log if ID is missing
                                if (!rdvId) {
                                    console.error('❌ Rendez-vous sans ID:', r);
                                }

                                return (
                                    <tr key={rdvId || Math.random()} className="hover:bg-indigo-50 transition-colors cursor-pointer">
                                        <td className="px-6 py-4 whitespace-nowrap">
                                            <div className="text-base text-gray-800 font-semibold">{patient.firstName} {patient.lastName}</div>
                                            <div className="text-xs text-gray-500 mt-0.5">{patient.phoneNumber}</div>
                                        </td>
                                        <td className="px-6 py-4 whitespace-nowrap">
                                            <div className="text-base text-gray-800 font-semibold">Dr. {medecin.firstName} {medecin.lastName}</div>
                                            <div className="text-xs text-indigo-500 mt-0.5">{medecin.specialization}</div>
                                        </td>
                                        <td className="px-6 py-4 whitespace-nowrap text-gray-600 font-medium">
                                            {/* Utilisation de l'icône Calendar */}
                                            <div className="flex items-center space-x-2">
                                                <Calendar className="w-4 h-4 text-indigo-500" />
                                                <span>{formatDate(r.dateRendezVous)}</span>
                                            </div>
                                        </td>
                                        <td className="px-6 py-4 whitespace-nowrap text-gray-600 font-medium">
                                            {/* Utilisation de l'icône Clock */}
                                            <div className="flex items-center space-x-2">
                                                <Clock className="w-4 h-4 text-indigo-500" />
                                                <span>{r.heureRdv || r.heureRendezVous || 'N/A'}</span>
                                            </div>
                                        </td>
                                        <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                                              <span className="bg-indigo-100 text-indigo-800 px-3 py-1 rounded-full text-xs font-medium">
                                                        {r.typeRendezVous || 'CONSULTATION'}
    </span>
                                        </td>
                                        <td className="px-6 py-4 whitespace-nowrap text-sm">
                                            {/* Affichage du statut avec le helper Block 1 */}
                                            {getStatusTag(r.status)}
                                        </td>
                                        <td className="px-6 py-4 whitespace-nowrap text-base font-medium">
                                            {/* Actions - Utiliser des styles plus esthétiques et cohérents */}
                                            <button
                                                onClick={() => {
                                                    if (!rdvId) {
                                                        console.error('❌ ID invalide pour édition:', r);
                                                        setError('ID de rendez-vous invalide');
                                                        return;
                                                    }
                                                    // Pass the full rdv object with the corrected ID
                                                    openEditAppointmentModal({ ...r, idRendezVous: rdvId });
                                                }}
                                                disabled={!rdvId}
                                                className="text-indigo-600 hover:text-indigo-800 p-1.5 rounded-full hover:bg-indigo-100 transition-colors mr-2 disabled:opacity-50 disabled:cursor-not-allowed"
                                                title="Modifier le RDV">
                                                <Edit className="w-5 h-5" />
                                            </button>
                                            <button
                                                onClick={() => {
                                                    if (!rdvId) {
                                                        console.error('❌ ID invalide pour suppression:', r);
                                                        setError('ID de rendez-vous invalide');
                                                        return;
                                                    }
                                                    handleDeleteAppointment(rdvId);
                                                }}
                                                disabled={!rdvId}
                                                className="text-red-600 hover:text-red-800 p-1.5 rounded-full hover:bg-red-100 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                                                title="Annuler le RDV">
                                                <Trash2 className="w-5 h-5" />
                                            </button>
                                        </td>
                                    </tr>
                                );
                            })
                        )}
                        </tbody>
                    </table>
                </div>
            </div>
        );
    };


// ============ RENDER MÉDECINS ============
    const renderDoctorsList = () => (
        <div className="bg-white rounded-xl shadow-md border border-gray-100">
            <div className="p-6 border-b border-gray-200">
                <div className="flex items-center justify-between mb-4">
                    <h2 className="text-xl font-bold text-gray-800">Liste des Médecins</h2>
                    <button onClick={() => setActiveMenu('add-doctor')}
                            className="bg-purple-600 text-white px-5 py-2.5 rounded-lg hover:bg-purple-700 flex items-center space-x-2 shadow-md transition-all">
                        <UserPlus className="w-4 h-4" />
                        <span className="font-medium">Ajouter Médecin</span>
                    </button>
                </div>
                <div className="relative">
                    <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
                    <input
                        type="text"
                        placeholder="Rechercher par nom, email ou spécialité..."
                        value={searchTermMedecins}
                        onChange={(e) => handleSearchMedecins(e.target.value)}
                        className="w-full pl-10 pr-4 py-2.5 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-500"
                    />
                </div>
            </div>

            <div className="overflow-x-auto">
                <table className="w-full">
                    <thead className="bg-gradient-to-r from-gray-50 to-gray-100">
                    <tr>
                        {['Médecin', 'Contact', 'Âge', 'Genre', 'Spécialité', 'Statut', 'Actions'].map(h => (
                            <th key={h} className="px-6 py-4 text-left text-xs font-semibold text-gray-600 uppercase">{h}</th>
                        ))}
                    </tr>
                    </thead>
                    <tbody className="divide-y divide-gray-200">
                    {loading ? (
                        <tr>
                            <td colSpan="7" className="px-6 py-12 text-center">
                                <Loader className="w-8 h-8 text-purple-600 animate-spin mx-auto" />
                                <p className="text-gray-500 mt-2">Chargement...</p>
                            </td>
                        </tr>
                    ) : medecins.map(m => (
                        <tr key={m.id} className="hover:bg-purple-50 transition-colors">
                            <td className="px-6 py-4">
                                <div className="flex items-center space-x-3">
                                    <div className="w-10 h-10 bg-purple-600 rounded-full flex items-center justify-center text-white text-sm font-bold shadow-md">
                                        {m.firstName?.charAt(0)}{m.lastName?.charAt(0)}
                                    </div>
                                    <div>
                                        <p className="font-semibold text-gray-800">Dr. {m.firstName} {m.lastName}</p>
                                        <p className="text-sm text-gray-500">{m.registrationNumber || 'N/A'}</p>
                                    </div>
                                </div>
                            </td>
                            <td className="px-6 py-4">
                                <p className="text-gray-800">{m.professionalEmail || m.email}</p>
                                <p className="text-sm text-gray-500">{m.phoneNumber || m.phone}</p>
                            </td>
                            <td className="px-6 py-4 text-gray-700 font-medium">{calculateAge(m.dateOfBirth)} ans</td>
                            <td className="px-6 py-4">
                                <span className="text-gray-700">
                                    {m.gender === 'MALE' ? 'Homme' : m.gender === 'FEMALE' ? 'Femme' : 'Autre'}
                                </span>
                            </td>
                            <td className="px-6 py-4">
                                <span className="bg-purple-100 text-purple-800 px-3 py-1 rounded-full text-sm font-medium">
                                    {m.specialization || 'Non définie'}
                                </span>
                            </td>
                            <td className="px-6 py-4">
                                <span className={`px-3 py-1 text-xs font-semibold rounded-full ${(m.isActive ?? m.active) ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'}`}>
                                    {(m.isActive ?? m.active) ? 'Actif' : 'Inactif'}
                                </span>
                            </td>
                            <td className="px-6 py-4">
                                <div className="flex space-x-2">
                                    <button onClick={() => openEditMedecinModal(m)} className="text-blue-600 hover:text-blue-800 p-2 hover:bg-blue-50 rounded-lg transition-colors" title="Modifier">
                                        <Edit className="w-5 h-5" />
                                    </button>
                                    {(m.isActive ?? m.active) ? (
                                        <button onClick={() => handleDeleteMedecin(m.id)} className="text-red-600 hover:text-red-800 p-2 hover:bg-red-50 rounded-lg transition-colors" title="Désactiver">
                                            <Trash2 className="w-5 h-5" />
                                        </button>
                                    ) : (
                                        <button onClick={() => handleReactivateMedecin(m.id)} className="text-green-600 hover:text-green-800 p-2 hover:bg-green-50 rounded-lg transition-colors" title="Réactiver">
                                            <CheckCircle className="w-5 h-5" />
                                        </button>
                                    )}
                                </div>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>

            {!loading && medecins.length === 0 && (
                <div className="p-12 text-center">
                    <Stethoscope className="w-16 h-16 text-gray-300 mx-auto mb-4" />
                    <p className="text-gray-500 text-lg">Aucun médecin trouvé</p>
                </div>
            )}
        </div>
    );

    // Fonction pour récupérer le nom complet d'un patient
    const getPatientName = (patientId) => {
        const patient = patients.find(p => p.id === patientId);
        return patient ? `${patient.firstName} ${patient.lastName}` : 'Inconnu';
    };

// Fonction pour récupérer le nom complet d'un médecin
    const getMedecinName = (medecinId) => {
        const medecin = medecins.find(m => m.id === medecinId);
        return medecin ? `Dr. ${medecin.firstName} ${medecin.lastName}` : 'Inconnu';
    };

    const renderAddDoctorForm = () => (
        <div className="bg-white rounded-xl shadow-md p-8 border border-gray-100">
            <h2 className="text-2xl font-bold text-gray-800 mb-6">Ajouter un Nouveau Médecin</h2>
            <div className="space-y-6">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                    {[
                        { label: 'Prénom *', key: 'firstName', type: 'text', placeholder: 'Ex: Ahmed' },
                        { label: 'Nom *', key: 'lastName', type: 'text', placeholder: 'Ex: Benali' },
                        { label: 'Date de Naissance *', key: 'dateOfBirth', type: 'date' },
                        { label: 'Email Professionnel *', key: 'professionalEmail', type: 'email', placeholder: 'medecin@email.com' },
                        { label: 'Téléphone *', key: 'phoneNumber', type: 'tel', placeholder: '0612345678' },
                        { label: "Numéro d'Inscription *", key: 'registrationNumber', type: 'text', placeholder: 'Ex: 12345' },
                        { label: 'Spécialité *', key: 'specialization', type: 'text', placeholder: 'Ex: Cardiologie' },
                    ].map(f => (
                        <div key={f.key}>
                            <label className="block text-sm font-semibold text-gray-700 mb-2">{f.label}</label>
                            <input
                                type={f.type}
                                value={newMedecin[f.key]}
                                onChange={(e) => setNewMedecin({ ...newMedecin, [f.key]: e.target.value })}
                                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-500"
                                placeholder={f.placeholder}
                            />
                        </div>
                    ))}
                    <div>
                        <label className="block text-sm font-semibold text-gray-700 mb-2">Genre</label>
                        <select
                            value={newMedecin.gender}
                            onChange={(e) => setNewMedecin({ ...newMedecin, gender: e.target.value })}
                            className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-500"
                        >
                            <option value="MALE">Homme</option>
                            <option value="FEMALE">Femme</option>
                            <option value="OTHER">Autre</option>
                        </select>
                    </div>
                </div>

                <div className="flex justify-end space-x-4 pt-6 border-t border-gray-200">
                    <button
                        onClick={() => {
                            setNewMedecin({
                                firstName: '', lastName: '', dateOfBirth: '', gender: 'MALE',
                                phoneNumber: '', professionalEmail: '', registrationNumber: '', specialization: ''
                            });
                            setActiveMenu('doctors-list');
                        }}
                        className="px-6 py-3 border-2 border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-50">
                        Annuler
                    </button>
                    <button
                        onClick={handleAddMedecin}
                        disabled={loading}
                        className="px-6 py-3 bg-purple-600 text-white rounded-lg font-medium hover:bg-purple-700 shadow-md disabled:opacity-50 flex items-center space-x-2">
                        {loading && <Loader className="w-4 h-4 animate-spin" />}
                        <span>Enregistrer</span>
                    </button>
                </div>
            </div>
        </div>
    );

    return (
        <div className="flex h-screen bg-gradient-to-br from-blue-50 via-gray-50 to-purple-50">
            <aside className={`${sidebarOpen ? 'w-64' : 'w-20'} bg-white shadow-xl transition-all duration-300 flex flex-col border-r border-gray-200`}>
                <div className="flex items-center justify-between p-4 border-b border-gray-200">
                    {sidebarOpen && (
                        <div className="flex items-center space-x-3">
                            <div className="w-10 h-10 bg-gradient-to-br from-blue-600 to-purple-600 rounded-2xl flex items-center justify-center shadow-lg">
                                <Stethoscope className="w-6 h-6 text-white" />
                            </div>
                            <span className="font-bold text-xl bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">MediConnect</span>
                        </div>
                    )}
                    <button onClick={() => setSidebarOpen(!sidebarOpen)} className="text-gray-600 hover:text-gray-800 p-2 hover:bg-gray-100 rounded-lg transition-colors">
                        {sidebarOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
                    </button>
                </div>

                <div className="p-4 border-b border-gray-200">
                    <div className="flex items-center space-x-3">
                        <div className="w-12 h-12 bg-gradient-to-br from-blue-600 to-purple-600 rounded-full flex items-center justify-center text-white font-bold text-lg shadow-lg">A</div>
                        {sidebarOpen && (
                            <div>
                                <p className="font-semibold text-gray-800">Admin</p>
                                <p className="text-sm text-gray-500">admin@mediconnect.com</p>
                            </div>
                        )}
                    </div>
                </div>

                <nav className="flex-1 p-4 space-y-2 overflow-y-auto">
                    {menuItems.map(item => (
                        <div key={item.id}>
                            {item.subItems ? (
                                <div>
                                    <button
                                        onClick={() => toggleMenu(item.id)}
                                        className="w-full flex items-center justify-between px-4 py-3 rounded-lg transition-all text-gray-600 hover:bg-blue-50"
                                    >
                                        <div className="flex items-center space-x-3">
                                            <item.icon className="w-5 h-5" />
                                            {sidebarOpen && <span className="font-medium">{item.label}</span>}
                                        </div>
                                        {sidebarOpen && (
                                            expandedMenus[item.id] ?
                                                <ChevronDown className="w-4 h-4" /> :
                                                <ChevronRight className="w-4 h-4" />
                                        )}
                                    </button>
                                    {sidebarOpen && expandedMenus[item.id] && (
                                        <div className="ml-4 mt-1 space-y-1">
                                            {item.subItems.map(subItem => (
                                                <button
                                                    key={subItem.id}
                                                    onClick={() => setActiveMenu(subItem.id)}
                                                    className={`w-full flex items-center space-x-3 px-4 py-2 rounded-lg transition-all text-sm ${
                                                        activeMenu === subItem.id ? 'bg-gradient-to-r from-blue-600 to-purple-600 text-white shadow-md' : 'text-gray-600 hover:bg-blue-50'
                                                    }`}
                                                >
                                                    <subItem.icon className="w-4 h-4" />
                                                    <span>{subItem.label}</span>
                                                </button>
                                            ))}
                                        </div>
                                    )}
                                </div>
                            ) : (
                                <button
                                    onClick={() => setActiveMenu(item.id)}
                                    className={`w-full flex items-center space-x-3 px-4 py-3 rounded-lg transition-all ${
                                        activeMenu === item.id ? 'bg-gradient-to-r from-blue-600 to-purple-600 text-white shadow-md' : 'text-gray-600 hover:bg-blue-50'
                                    }`}
                                >
                                    <item.icon className="w-5 h-5" />
                                    {sidebarOpen && <span className="font-medium">{item.label}</span>}
                                </button>
                            )}
                        </div>
                    ))}
                </nav>

                <div className="p-4 border-t border-gray-200">
                    <button
                        onClick={handleLogout}
                        className="w-full flex items-center space-x-3 px-4 py-3 text-red-600 hover:bg-red-50 rounded-lg transition-colors">
                        <LogOut className="w-5 h-5" />
                        {sidebarOpen && <span className="font-medium">Déconnexion</span>}
                    </button>
                </div>
            </aside>

            <main className="flex-1 overflow-y-auto">
                <header className="bg-white shadow-sm border-b border-gray-200 p-6">
                    <div className="flex items-center justify-between">
                        <div>
                            <h1 className="text-2xl font-bold text-gray-800">
                                {(() => {
                                    for (const item of menuItems) {
                                        if (item.id === activeMenu) return item.label;
                                        if (item.subItems) {
                                            const subItem = item.subItems.find(si => si.id === activeMenu);
                                            if (subItem) return subItem.label;
                                        }
                                    }
                                    return 'Dashboard';
                                })()}
                            </h1>
                            <p className="text-gray-500 text-sm mt-1">Bienvenue sur votre système de gestion hospitalière</p>
                        </div>
                        <div className="flex items-center space-x-3">
                            <button className="relative p-2 text-gray-600 hover:bg-gray-100 rounded-lg transition-colors">
                                <Bell className="w-6 h-6" />
                                <span className="absolute top-1 right-1 w-2 h-2 bg-red-500 rounded-full"></span>
                            </button>
                            <button className="p-2 text-gray-600 hover:bg-gray-100 rounded-lg transition-colors">
                                <Settings className="w-6 h-6" />
                            </button>
                        </div>
                    </div>
                </header>

                {success && (
                    <div className="mx-6 mt-6 bg-green-50 border-l-4 border-green-500 rounded-lg p-4 flex items-center space-x-3 shadow-md">
                        <CheckCircle className="w-5 h-5 text-green-600" />
                        <p className="text-green-800 font-medium">{success}</p>
                        <button onClick={() => setSuccess(null)} className="ml-auto text-green-600 hover:text-green-800">
                            <X className="w-5 h-5" />
                        </button>
                    </div>
                )}

                {error && (
                    <div className="mx-6 mt-6 bg-red-50 border-l-4 border-red-500 rounded-lg p-4 flex items-center space-x-3 shadow-md">
                        <AlertCircle className="w-5 h-5 text-red-600" />
                        <p className="text-red-800 font-medium">{error}</p>
                        <button onClick={() => setError(null)} className="ml-auto text-red-600 hover:text-red-800">
                            <X className="w-5 h-5" />
                        </button>
                    </div>
                )}

                <div className="p-6">
                    {activeMenu === 'dashboard' && renderDashboard()}
                    {activeMenu === 'patients-list' && renderPatientsList()}
                    {activeMenu === 'add-patient' && renderAddPatientForm()}

                    {/* Médecins */}
                    {activeMenu === 'doctors-list' && renderDoctorsList()}
                    {activeMenu === 'add-doctor' && renderAddDoctorForm()}

                    {/* Rendez-vous */}
                    {(activeMenu === 'appointments-list' || activeMenu === 'add-appointment') && (
                        activeMenu === 'add-appointment' ? (
                            <RendezVousForm
                                patients={patients.map(p => ({ patientId : p.id ?? p.patientId  ?? 0, prenom: p.firstName ?? p.prenom ?? '', nom: p.lastName ?? p.nom ?? '', email: p.email, phone: p.phoneNumber ?? p.phone }))}
                                medecins={medecins.map(m => ({ medecinId: m.id ?? m.medecinId ?? 0, nom: m.nom ?? m.lastName ?? '', prenom: m.prenom ?? m.firstName ?? '', specialite: m.specialite ?? m.speciality ?? '' }))}
                                onCreated={async () => { await fetchRendezvous(); setActiveMenu('appointments-list'); }}
                                onCancel={() => setActiveMenu('appointments-list')}
                            />
                        ) : (
                            renderAppointmentsList()

                        )

                    )}
                    {activeMenu === 'rendezvous' && <RendezVous />}

                    {/* Facturation */}
                    {activeMenu === 'invoices-list' && renderInvoicesList()}



                    {/* MODAL MODIFIER FACTURE */}

                    {activeMenu === 'add-invoice' && (
                        <div className="bg-white rounded-xl shadow-md p-8 border border-gray-100">
                            <h2 className="text-2xl font-bold text-gray-800 mb-6">Créer une Nouvelle Facture</h2>

                            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                                {/* Formulaire */}
                                <div className="lg:col-span-2 space-y-6">
                                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                                        {/* Patient */}
                                        <div>
                                            <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                <User className="w-4 h-4 inline mr-2" />
                                                Patient *
                                            </label>
                                            <select
                                                value={newFacture.patientId}
                                                onChange={(e) => {
                                                    const patientId = e.target.value;
                                                    setNewFacture({ ...newFacture, patientId, rendezVousId: '' });

                                                    // ✅ Si patient ET médecin sont sélectionnés, récupérer les RDV
                                                    if (patientId && newFacture.medecinId) {
                                                        fetchRendezvousByPatientAndMedecin(patientId, newFacture.medecinId);
                                                    } else {
                                                        setFilteredRendezvousByPatientAndMedecin([]);
                                                    }
                                                }}
                                                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                            >
                                                <option value="">Sélectionner un patient</option>
                                                {patients.map(p => (
                                                    <option key={p.id} value={p.id}>
                                                        {p.firstName} {p.lastName} - {p.cin}
                                                    </option>
                                                ))}
                                            </select>
                                        </div>

                                        {/* Médecin */}
                                        <div>
                                            <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                <Stethoscope className="w-4 h-4 inline mr-2" />
                                                Médecin *
                                            </label>
                                            <select
                                                value={newFacture.medecinId}
                                                onChange={(e) => {
                                                    const medecinId = e.target.value;
                                                    setNewFacture({ ...newFacture, medecinId, rendezVousId: '' });

                                                    // ✅ Si patient ET médecin sont sélectionnés, récupérer les RDV
                                                    if (newFacture.patientId && medecinId) {
                                                        fetchRendezvousByPatientAndMedecin(newFacture.patientId, medecinId);
                                                    } else {
                                                        setFilteredRendezvousByPatientAndMedecin([]);
                                                    }
                                                }}
                                                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                            >
                                                <option value="">Sélectionner un médecin</option>
                                                {medecins.map(m => (
                                                    <option key={m.id} value={m.id}>
                                                        Dr. {m.firstName} {m.lastName} - {m.specialization}
                                                    </option>
                                                ))}
                                            </select>
                                        </div>

                                        {/* Rendez-vous - Affiche seulement si patient ET médecin sont sélectionnés */}
                                        <div className="md:col-span-2">
                                            <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                <Calendar className="w-4 h-4 inline mr-2" />
                                                Rendez-vous *
                                            </label>

                                            {/* Message d'instruction */}
                                            {(!newFacture.patientId || !newFacture.medecinId) && (
                                                <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 flex items-start space-x-3">
                                                    <AlertCircle className="w-5 h-5 text-blue-600 mt-0.5" />
                                                    <div>
                                                        <p className="text-sm text-blue-800 font-medium">
                                                            Sélectionnez d'abord un patient et un médecin
                                                        </p>
                                                        <p className="text-xs text-blue-600 mt-1">
                                                            Les rendez-vous disponibles s'afficheront automatiquement
                                                        </p>
                                                    </div>
                                                </div>
                                            )}

                                            {/* Loading */}
                                            {loadingFilteredRdv && (
                                                <div className="bg-gray-50 border border-gray-200 rounded-lg p-4 flex items-center justify-center space-x-3">
                                                    <Loader className="w-5 h-5 text-blue-600 animate-spin" />
                                                    <p className="text-sm text-gray-600">Chargement des rendez-vous...</p>
                                                </div>
                                            )}

                                            {/* Select des RDV */}
                                            {newFacture.patientId && newFacture.medecinId && !loadingFilteredRdv && (
                                                <>
                                                    <select
                                                        value={newFacture.rendezVousId}
                                                        onChange={(e) => setNewFacture({ ...newFacture, rendezVousId: Number(e.target.value)})}
                                                        className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                                        disabled={filteredRendezvousByPatientAndMedecin.length === 0}
                                                    >
                                                        <option value="">
                                                            {filteredRendezvousByPatientAndMedecin.length === 0
                                                                ? 'Aucun rendez-vous trouvé'
                                                                : 'Sélectionner un rendez-vous'}
                                                        </option>
                                                        {filteredRendezvousByPatientAndMedecin.map(r => (
                                                            <option key={r.idRendezVous || r.id} value={r.idRendezVous || r.id}>
                                                                📅 {formatDate(r.dateRendezVous)} à {r.heureRdv} - {r.motif} ({r.status})
                                                            </option>
                                                        ))}
                                                    </select>

                                                    {/* Info sur les RDV trouvés */}
                                                    {filteredRendezvousByPatientAndMedecin.length > 0 && (
                                                        <div className="mt-2 bg-green-50 border border-green-200 rounded-lg p-3 flex items-start space-x-2">
                                                            <CheckCircle className="w-4 h-4 text-green-600 mt-0.5" />
                                                            <p className="text-xs text-green-800">
                                                                <strong>{filteredRendezvousByPatientAndMedecin.length}</strong> rendez-vous trouvé(s) entre{' '}
                                                                <strong>{patients.find(p => p.id === parseInt(newFacture.patientId))?.firstName} {patients.find(p => p.id === parseInt(newFacture.patientId))?.lastName}</strong>
                                                                {' '}et{' '}
                                                                <strong>Dr. {medecins.find(m => m.id === parseInt(newFacture.medecinId))?.firstName} {medecins.find(m => m.id === parseInt(newFacture.medecinId))?.lastName}</strong>
                                                            </p>
                                                        </div>
                                                    )}

                                                    {filteredRendezvousByPatientAndMedecin.length === 0 && (
                                                        <div className="mt-2 bg-yellow-50 border border-yellow-200 rounded-lg p-3 flex items-start space-x-2">
                                                            <AlertCircle className="w-4 h-4 text-yellow-600 mt-0.5" />
                                                            <p className="text-xs text-yellow-800">
                                                                Aucun rendez-vous trouvé entre ce patient et ce médecin.
                                                                Vous devez d'abord créer un rendez-vous.
                                                            </p>
                                                        </div>
                                                    )}
                                                </>
                                            )}
                                        </div>

                                        {/* Montant */}
                                        <div>
                                            <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                <DollarSign className="w-4 h-4 inline mr-2" />
                                                Montant (MAD) *
                                            </label>
                                            <input
                                                type="number"
                                                step="0.01"
                                                min="0"
                                                value={newFacture.amount}
                                                onChange={(e) => setNewFacture({ ...newFacture, amount: e.target.value })}
                                                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                                placeholder="Ex: 500.00"
                                            />
                                        </div>

                                        {/* Mode de Paiement */}
                                        <div>
                                            <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                <DollarSign className="w-4 h-4 inline mr-2" />
                                                Mode de Paiement *
                                            </label>
                                            <select
                                                value={newFacture.paymentMode}
                                                onChange={(e) => setNewFacture({ ...newFacture, paymentMode: e.target.value })}
                                                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                            >
                                                <option value="CASH">💵 Espèces</option>
                                                <option value="CARD">💳 Carte Bancaire</option>
                                                <option value="CHECK">📝 Chèque</option>
                                                <option value="TRANSFER">🏦 Virement</option>
                                                <option value="INSURANCE">🏥 Assurance</option>
                                            </select>
                                        </div>

                                        {/* Statut */}
                                        <div>
                                            <label className="block text-sm font-semibold text-gray-700 mb-2">
                                                <CheckCircle className="w-4 h-4 inline mr-2" />
                                                Statut *
                                            </label>
                                            <select
                                                value={newFacture.status}
                                                onChange={(e) => setNewFacture({ ...newFacture, status: e.target.value })}
                                                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                            >
                                                <option value="UNPAID">❌ Non Payée</option>
                                                <option value="PAID">✅ Payée</option>
                                                <option value="PARTIALLY_PAID">⚠️ Partiellement Payée</option>
                                                <option value="CANCELLED">🚫 Annulée</option>
                                            </select>
                                        </div>
                                    </div>

                                    {/* Description */}
                                    <div>
                                        <label className="block text-sm font-semibold text-gray-700 mb-2">
                                            <FileText className="w-4 h-4 inline mr-2" />
                                            Description
                                        </label>
                                        <textarea
                                            value={newFacture.description}
                                            onChange={(e) => setNewFacture({ ...newFacture, description: e.target.value })}
                                            className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                            placeholder="Détails de la consultation, actes médicaux..."
                                            rows="4"
                                            maxLength="500"
                                        />
                                        <p className="text-xs text-gray-500 mt-1">
                                            {newFacture.description?.length || 0} / 500 caractères
                                        </p>
                                    </div>

                                    {/* Buttons */}
                                    <div className="flex justify-end space-x-4 pt-6 border-t border-gray-200">
                                        <button
                                            onClick={() => {
                                                setNewFacture({
                                                    patientId: '', medecinId: '', rendezVousId: '', amount: '', description: '',
                                                    status: 'UNPAID', paymentMode: 'CASH'
                                                });
                                                setFilteredRendezvousByPatientAndMedecin([]);
                                                setActiveMenu('invoices-list');
                                            }}
                                            className="px-6 py-3 border-2 border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-50 transition-colors"
                                        >
                                            Annuler
                                        </button>
                                        <button
                                            onClick={handleAddFacture}
                                            disabled={loading || !newFacture.patientId || !newFacture.medecinId || !newFacture.rendezVousId || !newFacture.amount}
                                            className="px-6 py-3 bg-blue-600 text-white rounded-lg font-medium hover:bg-blue-700 shadow-md disabled:opacity-50 disabled:cursor-not-allowed flex items-center space-x-2"
                                        >
                                            {loading && <Loader className="w-4 h-4 animate-spin" />}
                                            <span>Créer la Facture</span>
                                        </button>
                                    </div>
                                </div>

                                {/* Prévisualisation */}
                                <div className="bg-gradient-to-br from-blue-50 to-purple-50 rounded-xl p-6 border border-blue-200 h-fit sticky top-6">
                                    <h3 className="text-lg font-bold text-gray-800 mb-4 flex items-center">
                                        <FileText className="w-5 h-5 mr-2 text-blue-600" />
                                        Aperçu de la Facture
                                    </h3>

                                    <div className="space-y-4">
                                        {/* Patient Info */}
                                        {newFacture.patientId && (
                                            <div className="bg-white rounded-lg p-4 shadow-sm">
                                                <p className="text-xs text-gray-500 uppercase font-semibold mb-1">Patient</p>
                                                <p className="font-semibold text-gray-800">
                                                    {patients.find(p => p.id === parseInt(newFacture.patientId))?.firstName} {patients.find(p => p.id === parseInt(newFacture.patientId))?.lastName}
                                                </p>
                                                <p className="text-sm text-gray-600">
                                                    {patients.find(p => p.id === parseInt(newFacture.patientId))?.email}
                                                </p>
                                                <p className="text-xs text-gray-500 mt-1">
                                                    📞 {patients.find(p => p.id === parseInt(newFacture.patientId))?.phoneNumber}
                                                </p>
                                            </div>
                                        )}

                                        {/* Medecin Info */}
                                        {newFacture.medecinId && (
                                            <div className="bg-white rounded-lg p-4 shadow-sm">
                                                <p className="text-xs text-gray-500 uppercase font-semibold mb-1">Médecin</p>
                                                <p className="font-semibold text-gray-800">
                                                    Dr. {medecins.find(m => m.id === parseInt(newFacture.medecinId))?.firstName} {medecins.find(m => m.id === parseInt(newFacture.medecinId))?.lastName}
                                                </p>
                                                <p className="text-sm text-gray-600">
                                                    {medecins.find(m => m.id === parseInt(newFacture.medecinId))?.specialization}
                                                </p>
                                            </div>
                                        )}

                                        {/* RDV Info */}
                                        {newFacture.rendezVousId && (
                                            <div className="bg-white rounded-lg p-4 shadow-sm">
                                                <p className="text-xs text-gray-500 uppercase font-semibold mb-1">Rendez-vous</p>
                                                <p className="font-semibold text-gray-800">
                                                    📅 {formatDate(filteredRendezvousByPatientAndMedecin.find(r => (r.idRendezVous || r.id) === parseInt(newFacture.rendezVousId))?.dateRendezVous)}
                                                </p>
                                                <p className="text-sm text-gray-600">
                                                    🕐 {filteredRendezvousByPatientAndMedecin.find(r => (r.idRendezVous || r.id) === parseInt(newFacture.rendezVousId))?.heureRdv}
                                                </p>
                                                <p className="text-sm text-gray-600 mt-1">
                                                    {filteredRendezvousByPatientAndMedecin.find(r => (r.idRendezVous || r.id) === parseInt(newFacture.rendezVousId))?.motif}
                                                </p>
                                            </div>
                                        )}

                                        {/* Amount & Payment */}
                                        {newFacture.amount && (
                                            <div className="bg-white rounded-lg p-4 shadow-sm border-2 border-blue-200">
                                                <p className="text-xs text-gray-500 uppercase font-semibold mb-1">Montant Total</p>
                                                <p className="text-3xl font-bold text-blue-600">
                                                    {parseFloat(newFacture.amount).toFixed(2)} MAD
                                                </p>
                                                <div className="mt-2 pt-2 border-t border-gray-200">
                                                    <p className="text-sm text-gray-600">
                                                        Mode: <span className="font-semibold">
                                        {newFacture.paymentMode === 'CASH' ? '💵 Espèces' :
                                            newFacture.paymentMode === 'CARD' ? '💳 Carte' :
                                                newFacture.paymentMode === 'CHECK' ? '📝 Chèque' :
                                                    newFacture.paymentMode === 'TRANSFER' ? '🏦 Virement' : '🏥 Assurance'}
                                    </span>
                                                    </p>
                                                    <p className="text-sm text-gray-600">
                                                        Statut: <span className={`font-semibold ${
                                                        newFacture.status === 'PAID' ? 'text-green-600' :
                                                            newFacture.status === 'PARTIALLY_PAID' ? 'text-orange-600' :
                                                                newFacture.status === 'CANCELLED' ? 'text-red-600' : 'text-gray-600'
                                                    }`}>
                                        {newFacture.status === 'PAID' ? '✅ Payée' :
                                            newFacture.status === 'PARTIALLY_PAID' ? '⚠️ Partiellement Payée' :
                                                newFacture.status === 'CANCELLED' ? '🚫 Annulée' : '❌ Non Payée'}
                                    </span>
                                                    </p>
                                                </div>
                                            </div>
                                        )}

                                        {/* Empty State */}
                                        {(!newFacture.patientId || !newFacture.medecinId || !newFacture.rendezVousId || !newFacture.amount) && (
                                            <div className="bg-yellow-50 border border-yellow-200 rounded-lg p-4 text-center">
                                                <AlertCircle className="w-8 h-8 text-yellow-600 mx-auto mb-2" />
                                                <p className="text-sm text-yellow-700">
                                                    Remplissez le formulaire pour voir l'aperçu
                                                </p>
                                            </div>
                                        )}
                                    </div>
                                </div>
                            </div>
                        </div>
                    )}
                </div>
            </main>
            {showEditFactureModal && selectedFacture && (
                <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4 backdrop-blur-sm">
                    <div className="bg-white rounded-xl shadow-2xl p-8 w-full max-w-2xl max-h-[90vh] overflow-y-auto border border-gray-200">
                        <div className="flex items-center justify-between mb-6">
                            <h2 className="text-2xl font-bold text-gray-800">Modifier Facture #{selectedFacture.id}</h2>
                            <button
                                onClick={() => { setShowEditFactureModal(false); setSelectedFacture(null); }}
                                className="text-gray-400 hover:text-gray-600 p-2 hover:bg-gray-100 rounded-lg transition-colors"
                            >
                                <X className="w-6 h-6" />
                            </button>
                        </div>

                        <div className="space-y-6">
                            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                                {/* Montant */}
                                <div className="md:col-span-2">
                                    <label className="block text-sm font-semibold text-gray-700 mb-2">
                                        <DollarSign className="w-4 h-4 inline mr-2" />
                                        Montant (MAD) *
                                    </label>
                                    <input
                                        type="number"
                                        step="0.01"
                                        min="0"
                                        value={selectedFacture.amount}
                                        onChange={(e) => setSelectedFacture({ ...selectedFacture, amount: e.target.value })}
                                        className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                                    />
                                </div>

                                {/* Mode de Paiement */}
                                <div>
                                    <label className="block text-sm font-semibold text-gray-700 mb-2">Mode de Paiement *</label>
                                    <select
                                        value={selectedFacture.paymentMode}
                                        onChange={(e) => setSelectedFacture({ ...selectedFacture, paymentMode: e.target.value })}
                                        className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                                    >
                                        <option value="CASH">💵 Espèces</option>
                                        <option value="CARD">💳 Carte Bancaire</option>
                                        <option value="CHECK">📝 Chèque</option>
                                        <option value="TRANSFER">🏦 Virement</option>
                                        <option value="INSURANCE">🏥 Assurance</option>
                                    </select>
                                </div>

                                {/* Statut */}
                                <div>
                                    <label className="block text-sm font-semibold text-gray-700 mb-2">Statut *</label>
                                    <select
                                        value={selectedFacture.status}
                                        onChange={(e) => setSelectedFacture({ ...selectedFacture, status: e.target.value })}
                                        className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                                    >
                                        <option value="UNPAID">❌ Non Payée</option>
                                        <option value="PAID">✅ Payée</option>
                                        <option value="PARTIALLY_PAID">⚠️ Partiellement Payée</option>
                                        <option value="CANCELLED">🚫 Annulée</option>
                                    </select>
                                </div>
                            </div>

                            {/* Description */}
                            <div>
                                <label className="block text-sm font-semibold text-gray-700 mb-2">Description</label>
                                <textarea
                                    value={selectedFacture.description || ''}
                                    onChange={(e) => setSelectedFacture({ ...selectedFacture, description: e.target.value })}
                                    className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500"
                                    rows="4"
                                    maxLength="500"
                                />
                            </div>

                            <div className="flex justify-end space-x-4 pt-6 border-t border-gray-200">
                                <button
                                    onClick={() => { setShowEditFactureModal(false); setSelectedFacture(null); }}
                                    className="px-6 py-3 border-2 border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-50 transition-colors"
                                >
                                    Annuler
                                </button>
                                <button
                                    onClick={handleEditFacture}
                                    disabled={loading}
                                    className="px-6 py-3 bg-green-600 text-white rounded-lg font-medium hover:bg-green-700 shadow-md transition-all disabled:opacity-50 flex items-center space-x-2"
                                >
                                    {loading && <Loader className="w-4 h-4 animate-spin" />}
                                    <span>Enregistrer</span>
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}
            {/* MODAL MODIFIER PATIENT */}
            {showEditModal && selectedPatient && (
                <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4 backdrop-blur-sm">
                    <div className="bg-white rounded-xl shadow-2xl p-8 w-full max-w-3xl max-h-[90vh] overflow-y-auto border border-gray-200">
                        <div className="flex items-center justify-between mb-6">
                            <h2 className="text-2xl font-bold text-gray-800">Modifier Patient</h2>
                            <button
                                onClick={() => { setShowEditModal(false); setSelectedPatient(null); }}
                                className="text-gray-400 hover:text-gray-600 p-2 hover:bg-gray-100 rounded-lg transition-colors">
                                <X className="w-6 h-6" />
                            </button>
                        </div>

                        <div className="space-y-6">
                            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                                {[
                                    { label: 'Prénom *', key: 'firstName', type: 'text' },
                                    { label: 'Nom *', key: 'lastName', type: 'text' },
                                    { label: 'CIN *', key: 'cin', type: 'text' },
                                    { label: 'Date de Naissance', key: 'dateOfBirth', type: 'date' },
                                    { label: 'Email *', key: 'email', type: 'email' },
                                    { label: 'Téléphone *', key: 'phoneNumber', type: 'tel' },
                                    { label: 'Adresse', key: 'address', type: 'text' },
                                    { label: "Contact d'Urgence", key: 'emergencyContact', type: 'tel' },
                                ].map(f => (
                                    <div key={f.key}>
                                        <label className="block text-sm font-semibold text-gray-700 mb-2">{f.label}</label>
                                        <input
                                            type={f.type}
                                            value={
                                                f.key === 'dateOfBirth'
                                                    ? (selectedPatient[f.key] ? selectedPatient[f.key].split('T')[0] : '')
                                                    : (selectedPatient[f.key] ?? '')
                                            }
                                            onChange={(e) => setSelectedPatient({ ...selectedPatient, [f.key]: e.target.value })}
                                            className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                        />
                                    </div>
                                ))}
                                <div>
                                    <label className="block text-sm font-semibold text-gray-700 mb-2">Genre</label>
                                    <select
                                        value={selectedPatient.gender}
                                        onChange={(e) => setSelectedPatient({ ...selectedPatient, gender: e.target.value })}
                                        className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500">
                                        <option value="MALE">Homme</option>
                                        <option value="FEMALE">Femme</option>
                                        <option value="OTHER">Autre</option>
                                    </select>
                                </div>
                                <div>
                                    <label className="block text-sm font-semibold text-gray-700 mb-2">Groupe Sanguin</label>
                                    <select
                                        value={selectedPatient.bloodType}
                                        onChange={(e) => setSelectedPatient({ ...selectedPatient, bloodType: e.target.value })}
                                        className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500">
                                        {bloodTypes.map(t => (<option key={t} value={t}>{formatBloodType(t)}</option>))}
                                    </select>
                                </div>
                            </div>

                            <div className="space-y-4">
                                <div>
                                    <label className="block text-sm font-semibold text-gray-700 mb-2">Allergies</label>
                                    <textarea
                                        value={selectedPatient.allergies || ''}
                                        onChange={(e) => setSelectedPatient({ ...selectedPatient, allergies: e.target.value })}
                                        className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                        rows="3" maxLength="500"
                                    />
                                </div>
                                <div>
                                    <label className="block text-sm font-semibold text-gray-700 mb-2">Historique Médical</label>
                                    <textarea
                                        value={selectedPatient.medicalHistory || ''}
                                        onChange={(e) => setSelectedPatient({ ...selectedPatient, medicalHistory: e.target.value })}
                                        className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                        rows="4" maxLength="1000"
                                    />
                                </div>
                            </div>

                            <div className="flex justify-end space-x-4 pt-6 border-t border-gray-200">
                                <button
                                    onClick={() => { setShowEditModal(false); setSelectedPatient(null); }}
                                    className="px-6 py-3 border-2 border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-50 transition-colors">
                                    Annuler
                                </button>
                                <button
                                    onClick={handleEditPatient}
                                    disabled={loading}
                                    className="px-6 py-3 bg-blue-600 text-white rounded-lg font-medium hover:bg-blue-700 shadow-md transition-all disabled:opacity-50 flex items-center space-x-2">
                                    {loading && <Loader className="w-4 h-4 animate-spin" />}
                                    <span>Enregistrer</span>
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}

            {/* MODAL MODIFIER MÉDECIN */}
            {showEditMedecinModal && selectedMedecin && (
                <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4 backdrop-blur-sm">
                    <div className="bg-white rounded-xl shadow-2xl p-8 w-full max-w-3xl max-h-[90vh] overflow-y-auto border border-gray-200">
                        <div className="flex items-center justify-between mb-6">
                            <h2 className="text-2xl font-bold text-gray-800">Modifier Médecin</h2>
                            <button
                                onClick={() => { setShowEditMedecinModal(false); setSelectedMedecin(null); }}
                                className="text-gray-400 hover:text-gray-600 p-2 hover:bg-gray-100 rounded-lg transition-colors">
                                <X className="w-6 h-6" />
                            </button>
                        </div>

                        <div className="space-y-6">
                            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                                {[
                                    { label: 'Prénom *', key: 'firstName', type: 'text' },
                                    { label: 'Nom *', key: 'lastName', type: 'text' },
                                    { label: 'Date de Naissance *', key: 'dateOfBirth', type: 'date' },
                                    { label: 'Email Professionnel *', key: 'professionalEmail', type: 'email' },
                                    { label: 'Téléphone *', key: 'phoneNumber', type: 'tel' },
                                    { label: "Numéro d'Inscription *", key: 'registrationNumber', type: 'text' },
                                    { label: 'Spécialité *', key: 'specialization', type: 'text' },
                                ].map(f => (
                                    <div key={f.key}>
                                        <label className="block text-sm font-semibold text-gray-700 mb-2">{f.label}</label>
                                        <input
                                            type={f.type}
                                            value={
                                                f.key === 'dateOfBirth'
                                                    ? (selectedMedecin[f.key] ? selectedMedecin[f.key].split('T')[0] : '')
                                                    : (selectedMedecin[f.key] ?? '')
                                            }
                                            onChange={(e) => setSelectedMedecin({ ...selectedMedecin, [f.key]: e.target.value })}
                                            className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-500"
                                        />
                                    </div>
                                ))}
                                <div>
                                    <label className="block text-sm font-semibold text-gray-700 mb-2">Genre</label>
                                    <select
                                        value={selectedMedecin.gender}
                                        onChange={(e) => setSelectedMedecin({ ...selectedMedecin, gender: e.target.value })}
                                        className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-500">
                                        <option value="MALE">Homme</option>
                                        <option value="FEMALE">Femme</option>
                                        <option value="OTHER">Autre</option>
                                    </select>
                                </div>
                            </div>

                            <div className="flex justify-end space-x-4 pt-6 border-t border-gray-200">
                                <button
                                    onClick={() => { setShowEditMedecinModal(false); setSelectedMedecin(null); }}
                                    className="px-6 py-3 border-2 border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-50 transition-colors">
                                    Annuler
                                </button>
                                <button
                                    onClick={handleEditMedecin}
                                    disabled={loading}
                                    className="px-6 py-3 bg-purple-600 text-white rounded-lg font-medium hover:bg-purple-700 shadow-md transition-all disabled:opacity-50 flex items-center space-x-2">
                                    {loading && <Loader className="w-4 h-4 animate-spin" />}
                                    <span>Enregistrer</span>
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}
            <RendezVousModal
                isOpen={showAppointmentModal}
                onClose={closeAppointmentModal}
                formData={appointmentFormData}
                setFormData={setAppointmentFormData}
                onSave={handleEditAppointment}
                patients={patients}
                medecins={medecins}
                isEdit={!!selectedAppointment}
                loading={loading}
                error={error}
                mode={selectedAppointment ? 'edit' : 'add'}
            />
        </div>
    );
}