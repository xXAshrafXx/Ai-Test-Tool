package main.aitesttool.services;

import main.aitesttool.dtos.FeatureDTO;
import main.aitesttool.dtos.UserStoryDTO;
import main.aitesttool.models.Feature;
import main.aitesttool.models.Test;
import main.aitesttool.models.UserStory;
import main.aitesttool.repositories.FeatureRepo;
import main.aitesttool.repositories.TestRepo;
import main.aitesttool.repositories.UserStoryRepo;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class ExcelImportService {
    @Autowired
    private TestRepo testRepository;

    @Autowired
    private UserStoryRepo userStoryRepository;

    @Autowired
    private FeatureRepo featureRepository;

    @Autowired
    private ModelMapper modelMapper;

    public Test importTest(MultipartFile file, String testName) throws IOException {
        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Test test = new Test();
        test.setName(testName);
        testRepository.save(test);

        // Process User Stories (Sheet 1)
        Sheet userStorySheet = workbook.getSheetAt(0);
        for (Row row : userStorySheet) {
            if (row.getRowNum() == 0) continue; // Skip header row
            if (getCellValue(row, 0).isEmpty()) break; // Skip empty row

            try {
                UserStoryDTO userStoryDTO = new UserStoryDTO();
                userStoryDTO.setDescription(getCellValue(row, 0));
                userStoryDTO.setAcceptanceCriteria(getCellValue(row, 1));
                userStoryDTO.setPriority(getCellValue(row, 2));

                UserStory userStory = modelMapper.map(userStoryDTO, UserStory.class);
                userStory.setTest(test);
                userStoryRepository.save(userStory);
            } catch (Exception e) {
                System.err.println("Error processing user story row " + row.getRowNum() + ": " + e.getMessage());
            }
        }

        // Process Features (Sheet 2)
        Sheet featureSheet = workbook.getSheetAt(1);
        for (Row row : featureSheet) {
            if (row.getRowNum() == 0) continue; // Skip header row
            if (getCellValue(row, 0).isEmpty()) break; // Skip empty row
            try {
                FeatureDTO featureDTO = new FeatureDTO();
                featureDTO.setDescription(getCellValue(row, 0));

                Feature feature = modelMapper.map(featureDTO, Feature.class);
                feature.setTest(test);

                featureRepository.save(feature);
            } catch (Exception e) {
                System.err.println("Error processing feature row " + row.getRowNum() + ": " + e.getMessage());
            }
        }

        return test;
    }

    private String getCellValue(Row row, int cellIndex) {
        Cell cell = row.getCell(cellIndex);
        if (cell != null) {
            switch (cell.getCellType()) {
                case STRING:
                    return cell.getStringCellValue();
                case NUMERIC:
                    return String.valueOf(cell.getNumericCellValue());
                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());
                default:
                    return "";
            }
        }
        return "";
    }
}
