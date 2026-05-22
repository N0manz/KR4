package tdsa.kr4.demo;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tdsa.kr4.exception.CustomExceptionA;
import tdsa.kr4.exception.CustomExceptionB;


@RestController
@RequestMapping("/demo")
public class DemoController {

    @GetMapping("/exception-a")
    public Map<String, Object> triggerExceptionA(@RequestParam(defaultValue = "0") int balance,
                                                 @RequestParam(defaultValue = "100") int amount) {
        if (balance < amount) {
            throw new CustomExceptionA(
                    "Insufficient funds: balance is " + balance + ", requested " + amount);
        }
        return Map.of("status", "ok", "balanceAfter", balance - amount);
    }

    @GetMapping("/exception-b/{id}")
    public Map<String, Object> triggerExceptionB(@PathVariable long id) {
        if (id != 1L) {
            throw new CustomExceptionB("Demo resource with id=" + id + " not found");
        }
        return Map.of("id", id, "name", "Demo resource");
    }
}
