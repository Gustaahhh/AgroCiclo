package com.ufs.gestaofazenda.Service;

import com.ufs.gestaofazenda.Config.ContextoUsuario;
import com.ufs.gestaofazenda.Entity.*;
import com.ufs.gestaofazenda.Repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RebanhoService {
    private final VinculoAnimalLoteRepository vinculoAnimalLoteRepository;
    private final ContextoUsuario contexto;

    public static void exigirLoteAtivo(Lote lote) {
        if (lote != null && !lote.isAtivo()) rejeitarLoteEncerrado();
    }

    public static void exigirLoteNaData(Lote lote, LocalDate data) {
        if (lote != null && !lote.isAtivo()
                && (lote.getDtaEncerramento() == null || !data.isBefore(lote.getDtaEncerramento()))) {
            rejeitarLoteEncerrado();
        }
    }

    private static void rejeitarLoteEncerrado() {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "O lote está encerrado para esta operação.");
    }

    public List<Long> composicaoOperacional(Lote lote, LocalDate data) {
        return vinculosNaData(lote, data).stream()
                .filter(v -> animalDisponivel(v.getAnimal(), data))
                .map(v -> v.getAnimal().getAnimalId())
                .sorted()
                .toList();
    }

    private static boolean animalDisponivel(Animal animal, LocalDate data) {
        return animal.isAtivo()
                || (animal.getDtaBaixa() != null && data.isBefore(animal.getDtaBaixa()));
    }

    public Lote loteNaData(Animal animal, LocalDate data) {
        if (!animalDisponivel(animal, data)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Animal baixado para a data informada.");
        }
        return vinculoAnimalLoteRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .filter(
                        v ->
                                v.getAnimal().getAnimalId().equals(animal.getAnimalId())
                                        && !data.isBefore(v.getDtaInicio())
                                        && (v.getDtaFim() == null || !data.isAfter(v.getDtaFim())))
                .map(VinculoAnimalLote::getLote)
                .findFirst()
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Animal sem vínculo histórico na data informada."));
    }

    public List<Long> composicao(Lote lote, LocalDate data) {
        return vinculosNaData(lote, data).stream()
                .map(v -> v.getAnimal().getAnimalId())
                .sorted()
                .toList();
    }

    private List<VinculoAnimalLote> vinculosNaData(Lote lote, LocalDate data) {
        return vinculoAnimalLoteRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .filter(
                        v ->
                                v.getLote().getLoteId().equals(lote.getLoteId())
                                        && !data.isBefore(v.getDtaInicio())
                                        && (v.getDtaFim() == null || !data.isAfter(v.getDtaFim())))
                .toList();
    }
}
