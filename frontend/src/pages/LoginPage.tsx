import {useState} from 'react'
import "../App.css"
import {useNavigate} from 'react-router-dom'

function LoginPage(){
    const[role,setRole]=useState('patient')
    const[email,setEmail]=useState('')
    const[password,setPassword]=useState('')
    const[error,setError]=useState('')

function getLoginUrl(){
        return role==='patient'?'/api/patients/login':'/api/dentists/login'
}

const navigate=useNavigate()

async function handleLogin(){
        try{
            const response=await fetch(getLoginUrl(),{
                method:'POST',
                headers:{'Content-Type':'application/json'},
                body:JSON.stringify({email,password}),
        })
            const data=await response.text()

   if (!response.ok) {
       setError(data)
       return
   }
   setError("")
    const parsed=JSON.parse(data);
    localStorage.setItem('token', parsed.token)
    localStorage.setItem('refreshToken', parsed.refreshToken)
    console.log(parsed)
            navigate('/')
        }catch (err){
        setError("Something went wrong, please try again")}
}
    return(
        <div className="login-page">
            <div className="login-card">
                <h1 className="title-row">Welcome Back</h1>
                <div className="role-toggle">
                    <div className={role==='dentist'?'role-toggle-thumb dentist':'role-toggle-thumb'}></div>
                    <span className={role==='patient'?'toggle-option active':'toggle-option'} onClick={()=>setRole('patient')}>Patient</span>
                    <span className={role==='dentist'?'toggle-option active':'toggle-option'} onClick={()=>setRole('dentist')}>Dentist</span>
                </div>

                <div className="login-fields">
                    <div className="field">
                        <label htmlFor="email">Email</label>
                        <input
                        id="email"
                        type="email"
                        value={email}
                        onChange={(e)=>setEmail(e.target.value)}
                        />
                    </div>
                    <div className="field">
                        <label htmlFor="password">Password</label>
                        <input
                            id="password"
                            type="password"
                            value={password}
                            onChange={(e)=>setPassword(e.target.value)}
                        />
                    </div>
                    {error && <p className="login-error">{error}</p>}
                    <button type="button" className="login-submit" onClick={handleLogin}>Log In</button>
                </div>

            </div>
        </div>
)
}
export default LoginPage