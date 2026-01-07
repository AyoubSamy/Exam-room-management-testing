package com.enset.exammanagement.service;

import com.enset.exammanagement.exception.BusinessRuleException;
import com.enset.exammanagement.exception.ResourceNotFoundException;
import com.enset.exammanagement.model.Exam;
import com.enset.exammanagement.model.Room;
import com.enset.exammanagement.repository.ExamRepository;
import com.enset.exammanagement.repository.RoomRepository;
import com.enset.exammanagement.service.impl.ExamServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

// @ExtendWith(MockitoExtension.class) est CRUCIAL : c'est lui qui initialise les @Mock
@ExtendWith(MockitoExtension.class)
class ExamServiceImplTest {

    // @Mock : Crée un "faux" objet Repository. Il ne se connecte PAS à la base de données.
    // C'est une coquille vide qu'on va programmer.
    @Mock
    private ExamRepository examRepository;

    @Mock
    private RoomRepository roomRepository;

    // @InjectMocks : Crée une instance REELLE de ExamService, mais injecte les Mocks ci-dessus
    // à l'intérieur (au lieu des vrais repositories).
    @InjectMocks
    private ExamServiceImpl examService;

    private Exam exam;
    private Room room;

    @BeforeEach
    void setUp() {
        // Initialisation des objets de test avant chaque méthode @Test
        exam = Exam.builder()
                .id(1L)
                .moduleName("Mathématiques")
                .startDateTime(LocalDateTime.now().plusDays(1))
                .durationMinutes(90)
                .studentCount(50)
                .build();
        // Note: Assure-toi que ta classe Exam a une méthode computeEndDateTime() ou gère ça
        // exam.computeEndDateTime(); 

        room = Room.builder()
                .id(10L)
                .name("Salle A")
                .capacity(80)
                .build();
    }

    @Test
    void assignRoomShouldThrowWhenCapacityInsufficient() {
        // 1. ARRANGE (Préparation)
        room.setCapacity(30); // On force une capacité insuffisante (30 places pour 50 étudiants)
        
        // On "enseigne" au Mock : "Si on te demande l'examen 1, retourne cet objet 'exam'"
        when(examRepository.findById(1L)).thenReturn(Optional.of(exam));
        // Idem pour la salle
        when(roomRepository.findById(10L)).thenReturn(Optional.of(room));

        // 2. ACT & ASSERT (Action & Vérification)
        // On s'attend à ce que l'appel lance une exception spécifique
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () ->
                examService.assignRoom(1L, 10L));

        // On vérifie que le message d'erreur est bien celui attendu
        assertEquals("Room capacity insufficient", exception.getMessage());
    }

    @Test
    void assignRoomShouldAssignWhenCapacitySufficient() {
        // 1. ARRANGE
        // Ici la salle a 80 places (défini dans setUp), donc ça passe.
        when(examRepository.findById(1L)).thenReturn(Optional.of(exam));
        when(roomRepository.findById(10L)).thenReturn(Optional.of(room));
        // On simule qu'aucun autre examen n'occupe cette salle à ce moment-là
        when(examRepository.findByRoom(room)).thenReturn(Collections.emptyList());

        // 2. ACT
        var response = examService.assignRoom(1L, 10L);

        // 3. ASSERT
        // On vérifie que le service nous retourne bien les infos de la salle assignée
        assertEquals(room.getId(), response.roomId());
        assertEquals(room.getName(), response.roomName());
    }

    @Test
    void assignRoomShouldThrowWhenExamMissing() {
        // Cas où l'examen n'existe pas en base
        when(examRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> examService.assignRoom(1L, 10L));
    }
}