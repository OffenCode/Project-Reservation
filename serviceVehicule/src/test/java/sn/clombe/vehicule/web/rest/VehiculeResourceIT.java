package sn.clombe.vehicule.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.clombe.vehicule.domain.VehiculeAsserts.*;
import static sn.clombe.vehicule.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import sn.clombe.vehicule.IntegrationTest;
import sn.clombe.vehicule.domain.Vehicule;
import sn.clombe.vehicule.domain.enumeration.EtatVehicule;
import sn.clombe.vehicule.domain.enumeration.Status;
import sn.clombe.vehicule.repository.VehiculeRepository;
import sn.clombe.vehicule.service.dto.VehiculeDTO;
import sn.clombe.vehicule.service.mapper.VehiculeMapper;

/**
 * Integration tests for the {@link VehiculeResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class VehiculeResourceIT {

    private static final String DEFAULT_MATRICULE = "AAAAAAAAAA";
    private static final String UPDATED_MATRICULE = "BBBBBBBBBB";

    private static final String DEFAULT_MARQUE = "AAAAAAAAAA";
    private static final String UPDATED_MARQUE = "BBBBBBBBBB";

    private static final Integer DEFAULT_ANNEE = 1;
    private static final Integer UPDATED_ANNEE = 2;

    private static final Long DEFAULT_PROPRIETAIRE_ID = 1L;
    private static final Long UPDATED_PROPRIETAIRE_ID = 2L;

    private static final Status DEFAULT_STATUS = Status.NON_CHARGE;
    private static final Status UPDATED_STATUS = Status.CHARGE;

    private static final EtatVehicule DEFAULT_ETAT = EtatVehicule.DISPONIBLE;
    private static final EtatVehicule UPDATED_ETAT = EtatVehicule.MAINTENANCE;

    private static final Boolean DEFAULT_A_GPS = false;
    private static final Boolean UPDATED_A_GPS = true;

    private static final String ENTITY_API_URL = "/api/vehicules";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private VehiculeRepository vehiculeRepository;

    @Autowired
    private VehiculeMapper vehiculeMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restVehiculeMockMvc;

    private Vehicule vehicule;

    private Vehicule insertedVehicule;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Vehicule createEntity() {
        return new Vehicule()
            .matricule(DEFAULT_MATRICULE)
            .marque(DEFAULT_MARQUE)
            .annee(DEFAULT_ANNEE)
            .proprietaireId(DEFAULT_PROPRIETAIRE_ID)
            .status(DEFAULT_STATUS)
            .etat(DEFAULT_ETAT)
            .aGps(DEFAULT_A_GPS);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Vehicule createUpdatedEntity() {
        return new Vehicule()
            .matricule(UPDATED_MATRICULE)
            .marque(UPDATED_MARQUE)
            .annee(UPDATED_ANNEE)
            .proprietaireId(UPDATED_PROPRIETAIRE_ID)
            .status(UPDATED_STATUS)
            .etat(UPDATED_ETAT)
            .aGps(UPDATED_A_GPS);
    }

    @BeforeEach
    void initTest() {
        vehicule = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedVehicule != null) {
            vehiculeRepository.delete(insertedVehicule);
            insertedVehicule = null;
        }
    }

    @Test
    @Transactional
    void createVehicule() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Vehicule
        VehiculeDTO vehiculeDTO = vehiculeMapper.toDto(vehicule);
        var returnedVehiculeDTO = om.readValue(
            restVehiculeMockMvc
                .perform(
                    post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(vehiculeDTO))
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            VehiculeDTO.class
        );

        // Validate the Vehicule in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedVehicule = vehiculeMapper.toEntity(returnedVehiculeDTO);
        assertVehiculeUpdatableFieldsEquals(returnedVehicule, getPersistedVehicule(returnedVehicule));

        insertedVehicule = returnedVehicule;
    }

    @Test
    @Transactional
    void createVehiculeWithExistingId() throws Exception {
        // Create the Vehicule with an existing ID
        vehicule.setId(1L);
        VehiculeDTO vehiculeDTO = vehiculeMapper.toDto(vehicule);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restVehiculeMockMvc
            .perform(post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(vehiculeDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Vehicule in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkMatriculeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        vehicule.setMatricule(null);

        // Create the Vehicule, which fails.
        VehiculeDTO vehiculeDTO = vehiculeMapper.toDto(vehicule);

        restVehiculeMockMvc
            .perform(post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(vehiculeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllVehicules() throws Exception {
        // Initialize the database
        insertedVehicule = vehiculeRepository.saveAndFlush(vehicule);

        // Get all the vehiculeList
        restVehiculeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(vehicule.getId().intValue())))
            .andExpect(jsonPath("$.[*].matricule").value(hasItem(DEFAULT_MATRICULE)))
            .andExpect(jsonPath("$.[*].marque").value(hasItem(DEFAULT_MARQUE)))
            .andExpect(jsonPath("$.[*].annee").value(hasItem(DEFAULT_ANNEE)))
            .andExpect(jsonPath("$.[*].proprietaireId").value(hasItem(DEFAULT_PROPRIETAIRE_ID.intValue())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].etat").value(hasItem(DEFAULT_ETAT.toString())))
            .andExpect(jsonPath("$.[*].aGps").value(hasItem(DEFAULT_A_GPS)));
    }

    @Test
    @Transactional
    void getVehicule() throws Exception {
        // Initialize the database
        insertedVehicule = vehiculeRepository.saveAndFlush(vehicule);

        // Get the vehicule
        restVehiculeMockMvc
            .perform(get(ENTITY_API_URL_ID, vehicule.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(vehicule.getId().intValue()))
            .andExpect(jsonPath("$.matricule").value(DEFAULT_MATRICULE))
            .andExpect(jsonPath("$.marque").value(DEFAULT_MARQUE))
            .andExpect(jsonPath("$.annee").value(DEFAULT_ANNEE))
            .andExpect(jsonPath("$.proprietaireId").value(DEFAULT_PROPRIETAIRE_ID.intValue()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.etat").value(DEFAULT_ETAT.toString()))
            .andExpect(jsonPath("$.aGps").value(DEFAULT_A_GPS));
    }

    @Test
    @Transactional
    void getNonExistingVehicule() throws Exception {
        // Get the vehicule
        restVehiculeMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingVehicule() throws Exception {
        // Initialize the database
        insertedVehicule = vehiculeRepository.saveAndFlush(vehicule);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the vehicule
        Vehicule updatedVehicule = vehiculeRepository.findById(vehicule.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedVehicule are not directly saved in db
        em.detach(updatedVehicule);
        updatedVehicule
            .matricule(UPDATED_MATRICULE)
            .marque(UPDATED_MARQUE)
            .annee(UPDATED_ANNEE)
            .proprietaireId(UPDATED_PROPRIETAIRE_ID)
            .status(UPDATED_STATUS)
            .etat(UPDATED_ETAT)
            .aGps(UPDATED_A_GPS);
        VehiculeDTO vehiculeDTO = vehiculeMapper.toDto(updatedVehicule);

        restVehiculeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, vehiculeDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(vehiculeDTO))
            )
            .andExpect(status().isOk());

        // Validate the Vehicule in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedVehiculeToMatchAllProperties(updatedVehicule);
    }

    @Test
    @Transactional
    void putNonExistingVehicule() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        vehicule.setId(longCount.incrementAndGet());

        // Create the Vehicule
        VehiculeDTO vehiculeDTO = vehiculeMapper.toDto(vehicule);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restVehiculeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, vehiculeDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(vehiculeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Vehicule in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchVehicule() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        vehicule.setId(longCount.incrementAndGet());

        // Create the Vehicule
        VehiculeDTO vehiculeDTO = vehiculeMapper.toDto(vehicule);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVehiculeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(vehiculeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Vehicule in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamVehicule() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        vehicule.setId(longCount.incrementAndGet());

        // Create the Vehicule
        VehiculeDTO vehiculeDTO = vehiculeMapper.toDto(vehicule);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVehiculeMockMvc
            .perform(put(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(vehiculeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Vehicule in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateVehiculeWithPatch() throws Exception {
        // Initialize the database
        insertedVehicule = vehiculeRepository.saveAndFlush(vehicule);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the vehicule using partial update
        Vehicule partialUpdatedVehicule = new Vehicule();
        partialUpdatedVehicule.setId(vehicule.getId());

        partialUpdatedVehicule.matricule(UPDATED_MATRICULE).annee(UPDATED_ANNEE).aGps(UPDATED_A_GPS);

        restVehiculeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedVehicule.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedVehicule))
            )
            .andExpect(status().isOk());

        // Validate the Vehicule in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertVehiculeUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedVehicule, vehicule), getPersistedVehicule(vehicule));
    }

    @Test
    @Transactional
    void fullUpdateVehiculeWithPatch() throws Exception {
        // Initialize the database
        insertedVehicule = vehiculeRepository.saveAndFlush(vehicule);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the vehicule using partial update
        Vehicule partialUpdatedVehicule = new Vehicule();
        partialUpdatedVehicule.setId(vehicule.getId());

        partialUpdatedVehicule
            .matricule(UPDATED_MATRICULE)
            .marque(UPDATED_MARQUE)
            .annee(UPDATED_ANNEE)
            .proprietaireId(UPDATED_PROPRIETAIRE_ID)
            .status(UPDATED_STATUS)
            .etat(UPDATED_ETAT)
            .aGps(UPDATED_A_GPS);

        restVehiculeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedVehicule.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedVehicule))
            )
            .andExpect(status().isOk());

        // Validate the Vehicule in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertVehiculeUpdatableFieldsEquals(partialUpdatedVehicule, getPersistedVehicule(partialUpdatedVehicule));
    }

    @Test
    @Transactional
    void patchNonExistingVehicule() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        vehicule.setId(longCount.incrementAndGet());

        // Create the Vehicule
        VehiculeDTO vehiculeDTO = vehiculeMapper.toDto(vehicule);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restVehiculeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, vehiculeDTO.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(vehiculeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Vehicule in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchVehicule() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        vehicule.setId(longCount.incrementAndGet());

        // Create the Vehicule
        VehiculeDTO vehiculeDTO = vehiculeMapper.toDto(vehicule);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVehiculeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(vehiculeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Vehicule in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamVehicule() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        vehicule.setId(longCount.incrementAndGet());

        // Create the Vehicule
        VehiculeDTO vehiculeDTO = vehiculeMapper.toDto(vehicule);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restVehiculeMockMvc
            .perform(
                patch(ENTITY_API_URL).with(csrf()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(vehiculeDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Vehicule in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteVehicule() throws Exception {
        // Initialize the database
        insertedVehicule = vehiculeRepository.saveAndFlush(vehicule);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the vehicule
        restVehiculeMockMvc
            .perform(delete(ENTITY_API_URL_ID, vehicule.getId()).with(csrf()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return vehiculeRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Vehicule getPersistedVehicule(Vehicule vehicule) {
        return vehiculeRepository.findById(vehicule.getId()).orElseThrow();
    }

    protected void assertPersistedVehiculeToMatchAllProperties(Vehicule expectedVehicule) {
        assertVehiculeAllPropertiesEquals(expectedVehicule, getPersistedVehicule(expectedVehicule));
    }

    protected void assertPersistedVehiculeToMatchUpdatableProperties(Vehicule expectedVehicule) {
        assertVehiculeAllUpdatablePropertiesEquals(expectedVehicule, getPersistedVehicule(expectedVehicule));
    }
}
