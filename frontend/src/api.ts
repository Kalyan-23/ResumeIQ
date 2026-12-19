import axios from 'axios'; export const api=axios.create({baseURL:import.meta.env.VITE_API_URL||'http://localhost:8080/api'}); export type Job={id:number;title:string;description:string;location?:string;requiredSkills:string;preferredSkills?:string;minExperienceYears:number}; export type Analysis={id:number;overallScore:number;skillScore:number;similarityScore:number;experienceScore:number;educationScore:number;projectsScore:number;matchedSkills:string;missingSkills:string;recommendations:string};


export type Account = {id:number;name:string;role:"CANDIDATE"|"RECRUITER"};
let account:Account|undefined;
let token:string|undefined;
export function currentAccount(){return account;}
export async function signIn(email:string,password:string){
 const {data}=await api.post('/auth/login',{email,password});
 account=data.user;token=data.token;
 return account!;
}
export async function signOut(){
 try{if(token)await api.post('/auth/logout');}finally{account=undefined;token=undefined;}
}
api.interceptors.request.use(config=>{if(token)config.headers.set('Authorization','Bearer '+token);return config;});
api.interceptors.response.use(response=>response,error=>{
 if(error.response?.status===401&&token){account=undefined;token=undefined;}
 return Promise.reject(error);
});
