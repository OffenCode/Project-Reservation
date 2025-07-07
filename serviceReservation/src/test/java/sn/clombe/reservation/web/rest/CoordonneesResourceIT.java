package sn.clombe.reservation.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.clombe.reservation.domain.CoordonneesAsserts.*;
import static sn.clombe.reservation.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
import sn.clombe.reservation.IntegrationTest;
import sn.clombe.reservation.domain.Coordonnees;
import sn.clombe.reservation.repository.CoordonneesRepository;
import sn.clombe.reservation.service.dto.CoordonneesDTO;
import sn.clombe.reservation.service.mapper.CoordonneesMapper;

/**
 * Integration tests for the {@link CoordonneesResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class CoordonneesResourceIT {

    private static final Double DEFAULT_LATITUDE = 1D;
    private static final Double UPDATED_LATITUDE = 2D;

    private static final Double DEFAULT_LONGITUDE = 1D;
    private static final Double UPDATED_LONGITUDE = 2D;

    private static final Instant DEFAULT_TIMESTAMP = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_TIMESTAMP = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/coordonnees";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CoordonneesRepository coordonneesRepository;

    @Autowired
    private CoordonneesMapper coordonneesMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCoordonneesMockMvc;

    private Coordonnees coordonnees;

    private Coordonnees insertedCoordonnees;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Coordonnees createEntity() {
        return new Coordonnees().latitude(DEFAULT_LATITUDE).longitude(DEFAULT_LONGITUDE).timestamp(DEFAULT_TIMESTAMP);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Coordonnees createUpdatedEntity() {
        return new Coordonnees().latitude(UPDATED_LATITUDE).longitude(UPDATED_LONGITUDE).timestamp(UPDATED_TIMESTAMP);
    }

    @BeforeEach
    void initTest() {
        coordonnees = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedCoordonnees != null) {
            coordonneesRepository.delete(insertedCoordonnees);
            insertedCoordonnees = null;
        }
    }

    @Test
    @Transactional
    void createCoordonnees() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);
        var returnedCoordonneesDTO = om.readValue(
            restCoordonneesMockMvc
                .perform(
                    post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(coordonneesDTO))
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CoordonneesDTO.class
        );

        // Validate the Coordonnees in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCoordonnees = coordonneesMapper.toEntity(returnedCoordonneesDTO);
        assertCoordonneesUpdatableFieldsEquals(returnedCoordonnees, getPersistedCoordonnees(returnedCoordonnees));

        insertedCoordonnees = returnedCoordonnees;
    }

    @Test
    @Transactional
    void createCoordonneesWithExistingId() throws Exception {
        // Create the Coordonnees with an existing ID
        coordonnees.setId(1L);
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restCoordonneesMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(coordonneesDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllCoordonnees() throws Exception {
        // Initialize the database
        insertedCoordonnees = coordonneesRepository.saveAndFlush(coordonnees);

        // Get all the coordonneesList
        restCoordonneesMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(coordonnees.getId().intValue())))
            .andExpect(jsonPath("$.[*].latitude").value(hasItem(DEFAULT_LATITUDE)))
            .andExpect(jsonPath("$.[*].longitude").value(hasItem(DEFAULT_LONGITUDE)))
            .andExpect(jsonPath("$.[*].timestamp").value(hasItem(DEFAULT_TIMESTAMP.toString())));
    }

    @Test
    @Transactional
    void getCoordonnees() throws Exception {
        // Initialize the database
        insertedCoordonnees = coordonneesRepository.saveAndFlush(coordonnees);

        // Get the coordonnees
        restCoordonneesMockMvc
            .perform(get(ENTITY_API_URL_ID, coordonnees.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(coordonnees.getId().intValue()))
            .andExpect(jsonPath("$.latitude").value(DEFAULT_LATITUDE))
            .andExpect(jsonPath("$.longitude").value(DEFAULT_LONGITUDE))
            .andExpect(jsonPath("$.timestamp").value(DEFAULT_TIMESTAMP.toString()));
    }

    @Test
    @Transactional
    void getNonExistingCoordonnees() throws Exception {
        // Get the coordonnees
        restCoordonneesMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCoordonnees() throws Exception {
        // Initialize the database
        insertedCoordonnees = coordonneesRepository.saveAndFlush(coordonnees);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the coordonnees
        Coordonnees updatedCoordonnees = coordonneesRepository.findById(coordonnees.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCoordonnees are not directly saved in db
        em.detach(updatedCoordonnees);
        updatedCoordonnees.latitude(UPDATED_LATITUDE).longitude(UPDATED_LONGITUDE).timestamp(UPDATED_TIMESTAMP);
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(updatedCoordonnees);

        restCoordonneesMockMvc
            .perform(
                put(ENTITY_API_URL_ID, coordonneesDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(coordonneesDTO))
            )
            .andExpect(status().isOk());

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCoordonneesToMatchAllProperties(updatedCoordonnees);
    }

    @Test
    @Transactional
    void putNonExistingCoordonnees() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        coordonnees.setId(longCount.incrementAndGet());

        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCoordonneesMockMvc
            .perform(
                put(ENTITY_API_URL_ID, coordonneesDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(coordonneesDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchCoordonnees() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        coordonnees.setId(longCount.incrementAndGet());

        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCoordonneesMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(coordonneesDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCoordonnees() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        coordonnees.setId(longCount.incrementAndGet());

        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCoordonneesMockMvc
            .perform(put(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(coordonneesDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateCoordonneesWithPatch() throws Exception {
        // Initialize the database
        insertedCoordonnees = coordonneesRepository.saveAndFlush(coordonnees);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the coordonnees using partial update
        Coordonnees partialUpdatedCoordonnees = new Coordonnees();
        partialUpdatedCoordonnees.setId(coordonnees.getId());

        partialUpdatedCoordonnees.latitude(UPDATED_LATITUDE).longitude(UPDATED_LONGITUDE);

        restCoordonneesMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCoordonnees.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCoordonnees))
            )
            .andExpect(status().isOk());

        // Validate the Coordonnees in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCoordonneesUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedCoordonnees, coordonnees),
            getPersistedCoordonnees(coordonnees)
        );
    }

    @Test
    @Transactional
    void fullUpdateCoordonneesWithPatch() throws Exception {
        // Initialize the database
        insertedCoordonnees = coordonneesRepository.saveAndFlush(coordonnees);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the coordonnees using partial update
        Coordonnees partialUpdatedCoordonnees = new Coordonnees();
        partialUpdatedCoordonnees.setId(coordonnees.getId());

        partialUpdatedCoordonnees.latitude(UPDATED_LATITUDE).longitude(UPDATED_LONGITUDE).timestamp(UPDATED_TIMESTAMP);

        restCoordonneesMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCoordonnees.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCoordonnees))
            )
            .andExpect(status().isOk());

        // Validate the Coordonnees in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCoordonneesUpdatableFieldsEquals(partialUpdatedCoordonnees, getPersistedCoordonnees(partialUpdatedCoordonnees));
    }

    @Test
    @Transactional
    void patchNonExistingCoordonnees() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        coordonnees.setId(longCount.incrementAndGet());

        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCoordonneesMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, coordonneesDTO.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(coordonneesDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCoordonnees() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        coordonnees.setId(longCount.incrementAndGet());

        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCoordonneesMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(coordonneesDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCoordonnees() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        coordonnees.setId(longCount.incrementAndGet());

        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCoordonneesMockMvc
            .perform(
                patch(ENTITY_API_URL).with(csrf()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(coordonneesDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteCoordonnees() throws Exception {
        // Initialize the database
        insertedCoordonnees = coordonneesRepository.saveAndFlush(coordonnees);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the coordonnees
        restCoordonneesMockMvc
            .perform(delete(ENTITY_API_URL_ID, coordonnees.getId()).with(csrf()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return coordonneesRepository.count();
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

    protected Coordonnees getPersistedCoordonnees(Coordonnees coordonnees) {
        return coordonneesRepository.findById(coordonnees.getId()).orElseThrow();
    }

    protected void assertPersistedCoordonneesToMatchAllProperties(Coordonnees expectedCoordonnees) {
        assertCoordonneesAllPropertiesEquals(expectedCoordonnees, getPersistedCoordonnees(expectedCoordonnees));
    }

    protected void assertPersistedCoordonneesToMatchUpdatableProperties(Coordonnees expectedCoordonnees) {
        assertCoordonneesAllUpdatablePropertiesEquals(expectedCoordonnees, getPersistedCoordonnees(expectedCoordonnees));
    }
}
