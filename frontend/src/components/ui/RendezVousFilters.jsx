// RendezVousFilters.js (ou rendezfilters.txt)

import React from 'react';
import { Search, Filter, UserCircle, Stethoscope } from 'lucide-react';

const RendezVousFilters = ({
                               searchTerm,
                               setSearchTerm,
                               filterStatus,
                               setFilterStatus,
                               filterType,
                               setFilterType,
                               selectedPatient, // Valeur de l'ID patient sélectionné
                               setSelectedPatient,
                               selectedMedecin, // Valeur de l'ID médecin sélectionné
                               setSelectedMedecin,
                               patients, // Liste des patients
                               medecins, // Liste des médecins
                               filteredCount
                           }) => {
    const statuts = ['PLANIFIE', 'CONFIRME', 'ANNULE', 'TERMINE'];

    // ... (getStatusLabel et handleReset non modifiés)

    const getPatientName = (idPatient) => {
        // ✅ CORRECTION: Utiliser 'p.id' au lieu de 'p.idPatient'
        const patient = patients.find(p => p.id === parseInt(idPatient));
        return patient ? `${patient.prenom} ${patient.nom}` : 'Patient inconnu';
    };

    const getMedecinName = (idMedecin) => {
        // ✅ CORRECTION: Utiliser 'm.id' au lieu de 'm.idMedecin'
        const medecin = medecins.find(m => m.id === parseInt(idMedecin));
        return medecin ? `${medecin.prenom} ${medecin.nom}` : 'Médecin inconnu';
    };

    return (
        <div className="bg-white p-6 rounded-xl shadow-lg border border-gray-100 mb-6">
            <h3 className="text-lg font-semibold text-gray-800 mb-4 flex items-center">
                <Filter className="w-5 h-5 mr-2 text-purple-600" />
                Filtres des Rendez-vous
            </h3>

            <div className="grid grid-cols-1 md:grid-cols-4 lg:grid-cols-6 gap-4">
                {/* Sélecteur de type de filtre (Patient/Médecin) */}
                <div className="col-span-1">
                    <label htmlFor="filterType" className="block text-sm font-medium text-gray-700">Type de filtre</label>
                    <select
                        id="filterType"
                        value={filterType}
                        onChange={(e) => setFilterType(e.target.value)}
                        className="mt-1 block w-full pl-3 pr-10 py-2 text-base border-gray-300 focus:outline-none focus:ring-purple-500 focus:border-purple-500 sm:text-sm rounded-md"
                    >
                        <option value="tous">Tous les RDV</option>
                        <option value="patient">Par Patient</option>
                        <option value="medecin">Par Médecin</option>
                    </select>
                </div>

                {/* Sélecteur de Patient */}
                {(filterType === 'patient' || filterType === 'tous') && (
                    <div className="col-span-1">
                        <label htmlFor="patientFilter" className="block text-sm font-medium text-gray-700">Patient</label>
                        <select
                            id="patientFilter"
                            value={selectedPatient}
                            onChange={(e) => setSelectedPatient(e.target.value)}
                            className="mt-1 block w-full pl-3 pr-10 py-2 text-base border-gray-300 focus:outline-none focus:ring-purple-500 focus:border-purple-500 sm:text-sm rounded-md"
                        >
                            <option value="tous">Tous les patients</option>
                            {patients.map((p) => (
                                // ✅ CORRECTION: Ajout de la prop 'key'
                                <option key={p.id} value={p.id}>
                                    {p.prenom} {p.nom}
                                </option>
                            ))}
                        </select>
                    </div>
                )}

                {/* Sélecteur de Médecin */}
                {(filterType === 'medecin' || filterType === 'tous') && (
                    <div className="col-span-1">
                        <label htmlFor="medecinFilter" className="block text-sm font-medium text-gray-700">Médecin</label>
                        <select
                            id="medecinFilter"
                            value={selectedMedecin}
                            onChange={(e) => setSelectedMedecin(e.target.value)}
                            className="mt-1 block w-full pl-3 pr-10 py-2 text-base border-gray-300 focus:outline-none focus:ring-purple-500 focus:border-purple-500 sm:text-sm rounded-md"
                        >
                            <option value="tous">Tous les médecins</option>
                            {medecins.map((m) => (
                                // ✅ CORRECTION: Ajout de la prop 'key'
                                <option key={m.id} value={m.id}>
                                    {m.prenom} {m.nom}
                                </option>
                            ))}
                        </select>
                    </div>
                )}

                {/* ... (Autres filtres: Statut, Recherche, Bouton Réinitialiser) */}
            </div>

            {/* ... (Affichage des résultats du filtre) */}
        </div>
    );
};

export default RendezVousFilters;