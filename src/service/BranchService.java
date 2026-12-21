package service;
import dao.BranchDAO;
import java.sql.SQLException;
import java.util.List;
import model.Branch;
public class BranchService {
    private BranchDAO branchDAO=new BranchDAO();

    public List<Branch> getAllbranch() throws SQLException{
        return branchDAO.findAll();
    }

    public Branch getBranch(int id)throws SQLException{
        return branchDAO.findById(id);
    }

    // insert 
    public void addBranch(String name,String city) throws SQLException{
         if (name == null || name.trim().isEmpty() || city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("Branch name and city are required!");
        }
        Branch newBranch=new Branch(0, name, city);
        branchDAO.insert(newBranch);
    }

    // Update
    public void updateBranch( int id,String name,String city)throws SQLException{
       if (id <= 0) {
        throw new IllegalArgumentException("Invalid branch id!");
    }
    boolean hasName = (name != null && !name.trim().isEmpty());
    boolean hasCity = (city != null && !city.trim().isEmpty());

    if (!hasName && !hasCity) {
        throw new IllegalArgumentException("Provide at least a valid name or city to update!");
    }

    Branch branch = getBranch(id);
    if (branch == null) {
        throw new IllegalArgumentException("Branch not found!");
    }

    if (hasName) branch.setName(name.trim());
    if (hasCity) branch.setCity(city.trim());
    branchDAO.update(branch);
    }
}
