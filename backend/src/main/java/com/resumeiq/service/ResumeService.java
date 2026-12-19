package com.resumeiq.service;
import com.resumeiq.entity.*; import com.resumeiq.nlp.TextAnalyzer; import com.resumeiq.repository.*; import org.apache.pdfbox.Loader; import org.apache.pdfbox.text.PDFTextStripper; import org.apache.poi.xwpf.usermodel.XWPFDocument; import org.springframework.stereotype.Service; import org.springframework.web.multipart.MultipartFile; import java.io.*; import java.nio.file.*; import java.util.*;
@Service public class ResumeService { private final ResumeRepository resumes; private final JobRepository jobs; private final AnalysisRepository analyses; public ResumeService(ResumeRepository r,JobRepository j,AnalysisRepository a){resumes=r;jobs=j;analyses=a;}
 public Resume upload(Long userId, MultipartFile file) throws IOException {
  String n=Optional.ofNullable(file.getOriginalFilename()).orElse("resume");
  n=n.replaceAll(".*[\\\\/]", ""); // strip any client-supplied directory prefix
  if(n.length()>255)throw new IllegalArgumentException("Filename is too long.");
  String text=extract(file);
  Resume r=new Resume();r.userId=userId;r.originalFilename=n;r.extractedText=text;r.extractedSkills=String.join(", ",TextAnalyzer.skills(text));return resumes.save(r);
 }
 private String pdf(InputStream in)throws IOException{try(var d=Loader.loadPDF(in.readAllBytes())){return new PDFTextStripper().getText(d);}}
 private String docx(InputStream in)throws IOException{try(var d=new XWPFDocument(in)){return d.getParagraphs().stream().map(p->p.getText()).reduce("",(a,b)->a+"\n"+b);}}
 public Analysis guestAnalysis(MultipartFile file,Long jobId)throws IOException {
  Job job=jobs.findById(jobId).filter(j->j.active).orElseThrow(()->new IllegalArgumentException("Select an available job."));
  return calculate(extract(file),job);
 }
 private String extract(MultipartFile file)throws IOException {
  if(file.isEmpty()||file.getSize()>5*1024*1024)throw new IllegalArgumentException("Select a non-empty PDF or DOCX file under 5 MB.");
  String name=Optional.ofNullable(file.getOriginalFilename()).orElse("").toLowerCase(Locale.ROOT);
  String text;
  try(InputStream in=file.getInputStream()){
   if(name.endsWith(".pdf"))text=pdf(in);else if(name.endsWith(".docx"))text=docx(in);else throw new IllegalArgumentException("Only PDF and DOCX files are supported.");
  }catch(IOException e){throw new IllegalArgumentException("The file could not be read. Check that it is a valid PDF or DOCX.");}
  if(text.isBlank()||text.length()>30000)throw new IllegalArgumentException("Resume must contain readable text of at most 30,000 characters.");
  return text;
 }
 private Analysis calculate(String text,Job j){Set<String> candidate=TextAnalyzer.skills(text),required=TextAnalyzer.skills(Objects.toString(j.requiredSkills,"")+" "+j.description);Set<String> hit=new TreeSet<>(candidate);hit.retainAll(required);Set<String> missing=new TreeSet<>(required);missing.removeAll(candidate);double skills=required.isEmpty()?0:100d*hit.size()/required.size(),sim=100*TextAnalyzer.cosine(text,j.description);Analysis a=new Analysis();a.jobId=j.id;a.skillScore=skills;a.similarityScore=sim;a.experienceScore=scoreExperience(text,j.minExperienceYears==null?0:j.minExperienceYears);a.educationScore=containsEducation(text)?100:0;a.projectsScore=text.toLowerCase(Locale.ROOT).contains("project")?80:0;a.overallScore=round(.40*skills+.25*sim+.15*a.experienceScore+.10*a.educationScore+.10*a.projectsScore);a.matchedSkills=String.join(", ",hit);a.missingSkills=String.join(", ",missing);a.recommendations=missing.isEmpty()?"Review the job requirements and highlight relevant project outcomes.":"Consider developing: "+String.join(", ",missing)+". Highlight relevant project outcomes where accurate.";return a;}
 public Analysis analyze(Long resumeId,Long jobId){
  Resume r=resumes.findById(resumeId).orElseThrow(()->new NoSuchElementException("Resume not found"));
  Job j=jobs.findById(jobId).filter(job->job.active).orElseThrow(()->new NoSuchElementException("Job not found"));
  Analysis a=calculate(r.extractedText,j);a.resumeId=resumeId;return analyses.save(a);
 }
 private double scoreExperience(String text,Integer min){var m=java.util.regex.Pattern.compile("(\\d+)\\+?\\s+years?").matcher(text.toLowerCase(Locale.ROOT));int max=0;while(m.find())max=Math.max(max,(int)Math.min(100,Double.parseDouble(m.group(1))));return min==0||max>=min?100:100d*max/min;} private boolean containsEducation(String s){return s.toLowerCase(Locale.ROOT).matches("(?s).*(bachelor|master|b\\.tech|bsc|degree).*");} private double round(double v){return Math.round(v*10)/10d;}
}
