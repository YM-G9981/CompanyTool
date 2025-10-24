import com.example.ToolApplication;
import com.example.repository.BusinessContractRepository;
import com.example.service.BusinessContractService;
import com.example.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = ToolApplication.class)
public class ToolApplicationTests {

    @Autowired
    private CategoryService businessContractRepository;
    @Test
    public void contextLoads() {
        // 测试应用上下文加载
        businessContractRepository.deleteCategory(1);
    }
}