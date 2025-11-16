import bind.Controller;
import bind.RequestMapping;
import common.HttpMethod;
import http.request.HttpRequest;
import http.response.HttpResponse;

@Controller
public class DefController {

    @RequestMapping(path = "/get")
    public HttpResponse defController(HttpRequest request) {
        return HttpResponse.ok("gay".getBytes(),  "text/plain");
    }

    @RequestMapping(path = "/post", method = HttpMethod.POST)
    public HttpResponse postController(HttpRequest request) {
        return HttpResponse.ok("post".getBytes(),  "text/html");
    }
}
