# notepadPlusPlusIoCs
Look for Chrysalis backdoor from compromise of Notepad++ hosting structures

https://www.rapid7.com/blog/post/tr-chrysalis-backdoor-dive-into-lotus-blossoms-toolkit/

The java runtime bitcode is in subfolder ./jar : notepadPlusPlusIoCs.jar  

To run you need JRE 17  
https://adoptium.net/fr/temurin/releases?version=17&os=any&arch=any
Don't forget to check Checksums  

If you downlaod zip archive :
Unzip and :  
  
- add subfolder ./bin to your user's path, logout and login windows and be in notepadPlusPlusIoCs.jar folder  
or  
- copy in subfolder ./bin notepadPlusPlusIoCs.jar and be in  

To run :  

java -jar notepadPlusPlusIoCs.jar  
by default will scan from root of the drive where is it and log level severe  
  
Arguments :  
log level : INFO, SEVERE (default)  
path  

Then look for ALERT in log file !
