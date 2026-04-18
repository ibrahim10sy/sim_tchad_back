package sim.SimTchad.service;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import sim.SimTchad.model.Personnel;
import sim.SimTchad.repository.PersonnelRepository;

@Service
@RequiredArgsConstructor
public class CustomUserDetailService  implements UserDetailsService{
    
    @Autowired
    PersonnelRepository personnelRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Personnel personnel = personnelRepository.findByEmail(username);
        if (personnel == null) {
            throw new UsernameNotFoundException("User not found");
        }
        
        return new org.springframework.security.core.userdetails.User(
                personnel.getEmail(), 
                personnel.getPassword(), 
                Collections.singletonList(new SimpleGrantedAuthority(personnel.getIdPersonnel().toString()))
        );
        
    }


}
