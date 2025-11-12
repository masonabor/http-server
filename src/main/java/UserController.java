import bind.Controller;
import bind.RequestMapping;
import http.HttpResponse;

@Controller("/users")
public class UserController {

    @RequestMapping(path = "/getUsers")
    public HttpResponse getUsers() {
        String users = "Yura, Ivan";
        return HttpResponse.ok(users.getBytes(), null);
    }
}
