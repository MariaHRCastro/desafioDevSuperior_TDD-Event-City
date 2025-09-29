package com.devsuperior.bds02.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.devsuperior.bds02.dto.EventDTO;
import com.devsuperior.bds02.entities.City;
import com.devsuperior.bds02.entities.Event;
import com.devsuperior.bds02.repositories.EventRepository;
import com.devsuperior.bds02.services.exceptions.DatabaseException;
import com.devsuperior.bds02.services.exceptions.EntityNotFoundException;



@Service
public class EventService {

	@Autowired
	private EventRepository repository;
	
	@Transactional
	public List<EventDTO> findAll(){
		List<Event> list = repository.findAll(Sort.by("name"));
		return list.stream().map(x -> new EventDTO(x)).collect(Collectors.toList());
	}
	
	@Transactional
	public EventDTO insert(EventDTO dto) {
		Event event = new Event(dto.getId(),dto.getName(),dto.getDate(),dto.getUrl(),new City(dto.getCityId(),null));
		repository.save(event);
		return new EventDTO(event);
	}
	
	
	@Transactional
	public EventDTO update(Long id, EventDTO dto) {
		try {
		Event entity = repository.getReferenceById(id);
		copyDtoToEntity(dto,entity);
		entity = repository.save(entity);
		return new EventDTO(entity);
		}catch(jakarta.persistence.EntityNotFoundException e) {
			throw new EntityNotFoundException("O id: "+ id + " não existe!");
		}
	}
	

	
	@Transactional(propagation = Propagation.SUPPORTS)
	public void delete(Long id) {

		if(!repository.existsById(id)) {
			throw new EntityNotFoundException("Categoria não encontrada!");
		}
		try {
			repository.deleteById(id);
		}
		catch(DataIntegrityViolationException e) {
			throw new DatabaseException("Falha de integridade referencial");
		}
		
	}
	
	
	
	
	private void copyDtoToEntity(EventDTO dto, Event entity) {
		entity.setName(dto.getName());
		entity.setDate(dto.getDate());
		entity.setUrl(dto.getUrl());
		entity.setCity(new City(dto.getCityId(),null));

	
	}
	
}
