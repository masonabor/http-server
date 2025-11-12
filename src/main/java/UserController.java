import bind.Controller;
import bind.RequestMapping;
import common.HttpMethod;
import http.HttpResponse;
import http.request.HttpRequest;

@Controller("/users")
public class UserController {

    @RequestMapping(path = "/getUsers")
    public HttpResponse getUsers() {
        String users = "Yura, Ivan";
        return HttpResponse.ok(users.getBytes());
    }

    @RequestMapping(method = HttpMethod.POST)
    public HttpResponse createUser(HttpRequest request) {
        return HttpResponse.ok(request.getBody().getBytes());
    }


}
