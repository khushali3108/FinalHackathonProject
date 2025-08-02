package testCases;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.*;
import pageObjects.CabBookingPage;
import pageObjects.GiftCardPage;
import pageObjects.HotelBookingPage;
import testBase.BaseClass;
import java.io.File;
import java.io.FileInputStream;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
public class CabBookingTest extends BaseClass {
	private static final Logger logger = LogManager.getLogger(CabBookingTest.class);
	@Test(priority = 1)
	public void testCabFare() throws InterruptedException {
		logger.info("***** Starting testCabFare *****");
      try {
          CabBookingPage cabBookingPage = new CabBookingPage(driver);
          logger.debug("CabBooking initialized.");
          cabBookingPage.bookCab();
          logger.info("Cab booking executed");
      } catch (Exception e) {
          logger.error("Exception occurred", e);
          Assert.fail("Cab booking test failed due to exception.");
      }
	}
	@Test(priority = 2)
	public void testInvalidEmailGiftCard() throws InterruptedException {
	    logger.info("***** Starting testInvalidEmailGiftCard *****");
	    try {
	        GiftCardPage giftCardPage = new GiftCardPage(driver);
	        logger.debug("GiftCard initialized.");
	        giftCardPage.clickGiftCardLink();
	        Thread.sleep(2000);
	        giftCardPage.selectFirstGiftCard();
	        FileInputStream fis = new FileInputStream(new File("src/test/resources/testdata/emails.xlsx"));
	        Workbook workbook = new XSSFWorkbook(fis);
	        Sheet sheet = workbook.getSheetAt(0);
	        int lastRowNum = sheet.getLastRowNum();
	        for (int i = 1; i <= lastRowNum; i++) {
	            Row row = sheet.getRow(i);
	            if (row != null) {
	                Cell emailCell = row.getCell(2); 
	                if (emailCell != null && emailCell.getCellType() == CellType.STRING) {
	                    String email = emailCell.getStringCellValue().trim();
	                    if (!email.isEmpty()) {
	                        logger.info("Testing email: {}", email);
	                        giftCardPage.senderEmailInput.clear();
	                        giftCardPage.enterInvalidEmail(email);
	                        giftCardPage.clickBuyNow();
	                        Thread.sleep(1000); 
	                        giftCardPage.takeScreenshotWithEmailErrorVisible();
	                        String errorMsg = giftCardPage.getEmailErrorMessage();
	                        logger.info("message: {}", errorMsg);
							if (!errorMsg.equals("enter Email id.")) {
							    logger.info("email ID: {}", email);
							} else {
							    logger.error("email ID detected: {}", email);
							    Assert.assertEquals(errorMsg, "enter a Email id.", "validation failed: " + email);
							}

	                    }
	                }
	            }
	        }

	        workbook.close();
	        fis.close();
	    } catch (Exception e) {
	        logger.error("Exception occurred", e);
	    }
	}
	@Test(priority = 3)
	public void testHotelAdultCount() throws InterruptedException {
		logger.info("***** Starting testHotelAdultCount *****");
	    try {
	        HotelBookingPage hotelPage = new HotelBookingPage(driver);
	        logger.debug("HotelBooking initialized.");
	        hotelPage.navigateToHotelSection();
	        logger.debug("hotel section.");
	        hotelPage.openGuestSelection();
	        logger.debug(" ");
	        hotelPage.openAdultDropdown();
	        logger.debug("dropdown");
	        String totalAdults = hotelPage.getTotalAdultsText();
	        logger.info("Adults: {}", totalAdults);
	        System.out.println("Adults are: " + totalAdults);
	    } catch (Exception e) {
	        logger.error("Exception occurred", e);
	        Assert.fail("Hotel adult count test failed due to exception.");
	    }
	}
}
