// src/api/rendezvous.js

const API_BASE_URL = 'http://localhost:8083';

const getAuthToken = () =>
    localStorage.getItem('token') ||
    localStorage.getItem('authToken') ||
    sessionStorage.getItem('authToken') ||
    '';

const getHeaders = () => {
    const token = getAuthToken();
    const headers = { 'Content-Type': 'application/json' };
    if (token) headers['Authorization'] = `Bearer ${token}`;
    return headers;
};

/**
 * ✅ HELPER: Convertit les données BACKEND → FRONTEND
 * Backend utilise: idPatient, idMedecin, idRendezVous
 * Frontend utilise: patientId, medecinId, id
 */
const fromBackend = (rdv) => {
    if (!rdv) return null;
    return {
        ...rdv,
        // Support des deux formats
        id: rdv.idRendezVous || rdv.id,
        patientId: rdv.idPatient || rdv.patientId,
        medecinId: rdv.idMedecin || rdv.medecinId,
    };
};

/**
 * ✅ HELPER: Convertit les données FRONTEND → BACKEND
 * Convertit patientId/medecinId → idPatient/idMedecin
 */
const toBackend = (data) => {
    const payload = {
        dateRendezVous: data.dateRendezVous,
        heureRdv: data.heureRdv,
        motif: data.motif,
        typeRendezVous: data.typeRendezVous,
        status: data.status,
        notes: data.notes,
        // ✅ CONVERSION CRITIQUE
        idPatient: data.patientId || data.idPatient,
        idMedecin: data.medecinId || data.idMedecin,
    };

    // Si c'est une mise à jour, inclure l'ID
    if (data.id || data.idRendezVous) {
        payload.idRendezVous = data.id || data.idRendezVous;
    }

    return payload;
};

export const rendezvousApi = {
    /**
     * Récupère tous les rendez-vous
     */
    async getAll() {
        try {
            const res = await fetch(`${API_BASE_URL}/api/rendezvous`, {
                method: 'GET',
                headers: getHeaders(),
            });

            if (!res.ok) throw new Error(`Erreur ${res.status}`);

            const data = await res.json();
            return Array.isArray(data) ? data.map(fromBackend) : [];
        } catch (error) {
            console.error('Erreur getAll rendezvous:', error);
            throw error;
        }
    },

    /**
     * Récupère les rendez-vous d'un patient
     */
    async getByPatient(patientId) {
        try {
            const res = await fetch(`${API_BASE_URL}/api/rendezvous/patient/${patientId}`, {
                method: 'GET',
                headers: getHeaders(),
            });

            if (!res.ok) throw new Error(`Erreur ${res.status}`);

            const data = await res.json();
            return Array.isArray(data) ? data.map(fromBackend) : [];
        } catch (error) {
            console.error('Erreur getByPatient:', error);
            throw error;
        }
    },

    /**
     * Récupère les rendez-vous entre un patient et un médecin
     */
    async getByPatientAndMedecin(patientId, medecinId) {
        try {
            const res = await fetch(
                `${API_BASE_URL}/api/rendezvous/patient/${patientId}/medecin/${medecinId}`,
                {
                    method: 'GET',
                    headers: getHeaders(),
                }
            );

            if (!res.ok) throw new Error(`Erreur ${res.status}`);

            const data = await res.json();
            return Array.isArray(data) ? data.map(fromBackend) : [];
        } catch (error) {
            console.error('Erreur getByPatientAndMedecin:', error);
            throw error;
        }
    },

    /**
     * Crée un nouveau rendez-vous
     */
    async create(data) {
        try {
            console.log('📤 Données avant conversion:', data);
            const payload = toBackend(data);
            console.log('📦 Payload envoyé au backend:', payload);

            const res = await fetch(`${API_BASE_URL}/api/rendezvous`, {
                method: 'POST',
                headers: getHeaders(),
                body: JSON.stringify(payload),
            });

            if (!res.ok) {
                const errorText = await res.text();
                console.error('❌ Erreur backend:', errorText);
                throw new Error(`Erreur ${res.status}: ${errorText}`);
            }

            const result = await res.json();
            console.log('✅ Rendez-vous créé:', result);
            return fromBackend(result);
        } catch (error) {
            console.error('Erreur create rendezvous:', error);
            throw error;
        }
    },

    /**
     * Met à jour un rendez-vous
     */
    async update(id, data) {
        try {
            const payload = toBackend({ ...data, id });
            console.log('📤 Mise à jour RDV #' + id, payload);

            const res = await fetch(`${API_BASE_URL}/api/rendezvous/${id}`, {
                method: 'PUT',
                headers: getHeaders(),
                body: JSON.stringify(payload),
            });

            if (!res.ok) {
                const errorText = await res.text();
                throw new Error(`Erreur ${res.status}: ${errorText}`);
            }

            const result = await res.json();
            return fromBackend(result);
        } catch (error) {
            console.error('Erreur update rendezvous:', error);
            throw error;
        }
    },

    /**
     * Annule un rendez-vous (mise à jour du statut)
     */
    async updateStatus(id, status) {
        try {
            const res = await fetch(`${API_BASE_URL}/api/rendezvous/${id}/status`, {
                method: 'PUT',
                headers: getHeaders(),
                body: JSON.stringify({ status }),
            });

            if (!res.ok) {
                const errorText = await res.text();
                throw new Error(`Erreur ${res.status}: ${errorText}`);
            }

            const result = await res.json();
            return fromBackend(result);
        } catch (error) {
            console.error('Erreur updateStatus:', error);
            throw error;
        }
    },

    /**
     * Supprime un rendez-vous (suppression physique)
     */
    async delete(id) {
        try {
            const res = await fetch(`${API_BASE_URL}/api/rendezvous/${id}`, {
                method: 'DELETE',
                headers: getHeaders(),
            });

            if (!res.ok) {
                const errorText = await res.text();
                throw new Error(`Erreur ${res.status}: ${errorText}`);
            }

            return true;
        } catch (error) {
            console.error('Erreur delete rendezvous:', error);
            throw error;
        }
    },

    /**
     * Récupère tous les patients (pour les selects)
     */
    async getAllPatients() {
        try {
            const res = await fetch('http://localhost:8081/api/patients?size=1000', {
                method: 'GET',
                headers: getHeaders(),
            });

            if (!res.ok) throw new Error(`Erreur ${res.status}`);

            const data = await res.json();
            const patients = Array.isArray(data) ? data : (data.content || []);

            // Mapper vers le format frontend
            return patients.map(p => ({
                patientId: p.id,
                idPatient: p.id,
                nom: p.lastName || p.nom,
                prenom: p.firstName || p.prenom,
                email: p.email,
                phone: p.phoneNumber || p.phone,
            }));
        } catch (error) {
            console.error('Erreur getAllPatients:', error);
            return [];
        }
    },

    /**
     * Récupère tous les médecins (pour les selects)
     */
    async getAllMedecins() {
        try {
            const res = await fetch('http://localhost:8082/api/doctors?size=1000', {
                method: 'GET',
                headers: getHeaders(),
            });

            if (!res.ok) throw new Error(`Erreur ${res.status}`);

            const data = await res.json();
            const medecins = Array.isArray(data) ? data : (data.content || []);

            // Mapper vers le format frontend
            return medecins.map(m => ({
                medecinId: m.id,
                idMedecin: m.id,
                nom: m.lastName || m.nom,
                prenom: m.firstName || m.prenom,
                specialite: m.specialization || m.specialite,
            }));
        } catch (error) {
            console.error('Erreur getAllMedecins:', error);
            return [];
        }
    },
};

export default rendezvousApi;