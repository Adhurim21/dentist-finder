package com.dentalfinder.dentist_finder.controller;


import com.dentalfinder.dentist_finder.dto.DentistResponseDTO;
import com.dentalfinder.dentist_finder.dto.LogInRequestDto;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.service.DentistService;
import org.modelmapper.ModelMapper;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/DentistController")
public class DentistController {

    private final DentistService dentistService;
    private final ModelMapper modelMapper;

    public DentistController(DentistService dentistService, ModelMapper modelMapper) {
        this.dentistService = dentistService;
        this.modelMapper = modelMapper;
    }

    @PostMapping("/register")
    public DentistResponseDTO register(@RequestBody  Dentist dentist){
        Dentist newDentist=dentistService.registerDentist(dentist);
        return modelMapper.map(newDentist,DentistResponseDTO.class);
    }

    @PostMapping("/logIn")
    public DentistResponseDTO logIn(@RequestBody LogInRequestDto request){
        Dentist newDentist=dentistService.login(request.getEmail(),request.getPassword());
        return modelMapper.map(newDentist,DentistResponseDTO.class);
    }
}
