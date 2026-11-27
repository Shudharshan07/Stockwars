package com.github.shudharshan07.stockwars.wars;

import com.github.shudharshan07.stockwars.user.User;
import com.github.shudharshan07.stockwars.user.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wars")
public class WarsController {

    @Autowired
    private WarService service;

    @PostMapping("/create_war")
    public ResponseEntity<Wars> createWar(@RequestBody WarConfig config, @AuthenticationPrincipal UserPrincipal userPrincipal)
    {
        User user = userPrincipal.getUser();
        Wars wars = service.createWar(config, user);
        Wars join_wars = service.joinWar(wars.getWarCode(), user);
        return ResponseEntity.ok(join_wars);
    }

    @DeleteMapping("/delete_war/{war_id}")
    public ResponseEntity<String> deleteWar(@PathVariable UUID war_id, @AuthenticationPrincipal UserPrincipal userPrincipal)
    {
        User user = userPrincipal.getUser();
        return ResponseEntity.ok(service.deleteWar(war_id, user));
    }

    @PostMapping("/join_war/{war_code}")
    public ResponseEntity<Wars> joinWar(@PathVariable String war_code, @AuthenticationPrincipal UserPrincipal userPrincipal)
    {
        User user = userPrincipal.getUser();
        return ResponseEntity.ok(service.joinWar(war_code, user));
    }
}

