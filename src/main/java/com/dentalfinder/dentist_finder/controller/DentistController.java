package com.dentalfinder.dentist_finder.controller;


import com.dentalfinder.dentist_finder.dto.DentistResponseDTO;
import com.dentalfinder.dentist_finder.dto.LogInRequestDto;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.service.DentistService;
import org.modelmapper.ModelMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dentists")
public class DentistController {

    private final DentistService dentistService;
    private final ModelMapper modelMapper;

    public DentistController(DentistService dentistService, ModelMapper modelMapper) {
        this.dentistService = dentistService;
        this.modelMapper = modelMapper;
    }

    @GetMapping("/search/firstName")
    public List<DentistResponseDTO>searchByFirstName(@RequestParam String firstName){
        List<Dentist>dentists=dentistService.searchByFirstName(firstName);
        return dentists.stream()
                .map(dentist -> modelMapper.map(dentist, DentistResponseDTO.class))
                .toList();
    }

    @GetMapping("/search/lastName")
    public List<DentistResponseDTO>searchByLastName(@RequestParam String lastName){
        List<Dentist> dentists =dentistService.searchByLastName(lastName);
        return dentists.stream()
                .map(dentist -> modelMapper.map(dentist, DentistResponseDTO.class))
                .toList();
    }

    @GetMapping("/{id}")
    public DentistResponseDTO getDentistById(@PathVariable Long id){
        Dentist dentist=dentistService.getDentistById(id);
        return modelMapper.map(dentist, DentistResponseDTO.class);
    }

    @PostMapping("/register")
    public DentistResponseDTO register(@RequestBody  Dentist dentist){
        Dentist newDentist=dentistService.registerDentist(dentist);
        return modelMapper.map(newDentist,DentistResponseDTO.class);
    }

    @PostMapping("/login")
    public DentistResponseDTO login(@RequestBody LogInRequestDto request){
        Dentist newDentist=dentistService.login(request.getEmail(),request.getPassword());
        return modelMapper.map(newDentist,DentistResponseDTO.class);
    }

    @GetMapping("/search/city")
    public List<DentistResponseDTO>searchByCity(@RequestParam String city ){
        List<Dentist> dentists=dentistService.searchByCity(city);
        return dentists.stream()
                .map(dentist->modelMapper.map(dentist,DentistResponseDTO.class))
                .toList();
    }
    @GetMapping("/search/insurance")
    public List<DentistResponseDTO>searchByInsurancePlan(@RequestParam Long insurancePlanId){
        List<Dentist>dentists=dentistService.searchByInsurancePlan(insurancePlanId);
        return dentists.stream()
                .map(dentist -> modelMapper.map(dentist, DentistResponseDTO.class))
                .toList();
    }
    @GetMapping("/search/speciality")
    public List<DentistResponseDTO>searchBySpeciality(@RequestParam String speciality){
        List<Dentist> dentists=dentistService.searchBySpeciality(speciality);
        return dentists.stream()
                .map(dentist -> modelMapper.map(dentist, DentistResponseDTO.class))
                .toList();
    }
}